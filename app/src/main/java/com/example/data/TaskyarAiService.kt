package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "TaskyarAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class AiBriefDraft(
    val title: String,
    val summary: String,
    val executionMode: ExecutionMode,
    val commitmentType: CommitmentType,
    val riskLevel: RiskLevel,
    val acceptanceCriteria: String,
    val outOfScope: String,
    val unansweredQuestions: List<String>
)

data class AiDeliveryCheckResult(
    val statusLabel: String,
    val mismatches: List<String>,
    val reminderNote: String
)

class TaskyarAiService {

    private val briefSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short Persian task title"),
            "summary" to Schema.string(description = "Refined Persian task description"),
            "executionMode" to Schema.enumeration(listOf("ONLINE", "IN_PERSON", "HYBRID")),
            "commitmentType" to Schema.enumeration(listOf("OUTCOME", "TIME_PRESENCE", "DOCUMENTED_EFFORT", "DISCOVERY")),
            "riskLevel" to Schema.enumeration(listOf("GREEN", "YELLOW", "ORANGE", "RED")),
            "acceptanceCriteria" to Schema.string(description = "Measurable Persian acceptance criteria"),
            "outOfScope" to Schema.string(description = "What is explicitly outside scope in Persian"),
            "unansweredQuestions" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 unanswered contract questions in Persian"
            )
        )
    )

    private val deliverySchema = Schema.obj(
        properties = mapOf(
            "statusLabel" to Schema.string(description = "Short Persian advisory status label"),
            "mismatches" to Schema.array(
                items = Schema.string(),
                description = "Missing items or count mismatches in Persian"
            ),
            "reminderNote" to Schema.string(description = "One concise advisory reminder in Persian")
        )
    )

    private fun briefConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = briefSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun deliveryConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = deliverySchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun textConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryBriefModel by lazy {
        Firebase.ai.generativeModel("gemini-4-hydrogen", generationConfig = briefConfig(ThinkingLevel.LOW))
    }
    private val fallbackBriefModel by lazy {
        Firebase.ai.generativeModel("gemini-3.5-flash-lite", generationConfig = briefConfig(ThinkingLevel.MINIMAL))
    }

    private val primaryDeliveryModel by lazy {
        Firebase.ai.generativeModel("gemini-4-hydrogen", generationConfig = deliveryConfig(ThinkingLevel.LOW))
    }
    private val fallbackDeliveryModel by lazy {
        Firebase.ai.generativeModel("gemini-3.5-flash-lite", generationConfig = deliveryConfig(ThinkingLevel.MINIMAL))
    }

    private val primaryTextModel by lazy {
        Firebase.ai.generativeModel("gemini-4-hydrogen", generationConfig = textConfig(ThinkingLevel.LOW))
    }
    private val fallbackTextModel by lazy {
        Firebase.ai.generativeModel("gemini-3.5-flash-lite", generationConfig = textConfig(ThinkingLevel.MINIMAL))
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(AI_TAG, "Primary model transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    // Moment 1 (PDF Page 25): Draft structured brief & unanswered questions (NEVER sets a binding price)
    suspend fun draftBriefFromRawNote(rawNote: String): Result<AiBriefDraft> {
        val prompt = """
            تو دستیار ساخت پیش‌نویس تسک در اپلیکیشن «ورکی» هستی.
            خط قرمز: هرگز قیمت نهایی، تعلیق حساب یا رأی قطعی اعلام نکن.
            از متن خام زیر یک پیش‌نویس شفاف فارسی بساز و حداکثر ۴ پرسش بی‌پاسخ قراردادی (از بین: نتیجه و مرز، ورودی، اجرا، تحویل، پذیرش، حقوق و دسترسی، استثنا) را مشخص کن.
            اگر متن حاوی درخواست تقلب، نظر جعلی، رمز یک‌بارمصرف یا اجارهٔ حساب باشد، riskLevel را RED بگذار.
            متن کاربر:
            $rawNote
        """.trimIndent()

        return try {
            val jsonString = runWithFallback(primaryBriefModel, fallbackBriefModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (jsonString.isBlank()) return Result.failure(IllegalStateException("پاسخ خالی از دستیار هوشمند دریافت شد."))
            val json = JSONObject(jsonString)
            val qArr = json.optJSONArray("unansweredQuestions")
            val questions = if (qArr != null) {
                (0 until qArr.length()).mapNotNull { qArr.optString(it).takeIf(String::isNotBlank) }
            } else emptyList()
            Result.success(
                AiBriefDraft(
                    title = json.optString("title", "تسک جدید").take(140),
                    summary = json.optString("summary", rawNote).take(1500),
                    executionMode = ExecutionMode.fromRaw(json.optString("executionMode", "ONLINE")),
                    commitmentType = CommitmentType.fromRaw(json.optString("commitmentType", "OUTCOME")),
                    riskLevel = RiskLevel.fromRaw(json.optString("riskLevel", "GREEN")),
                    acceptanceCriteria = json.optString("acceptanceCriteria", "").take(800),
                    outOfScope = json.optString("outOfScope", "").take(600),
                    unansweredQuestions = questions
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Brief drafting timed out", e)
            Result.failure(Exception("زمان پاسخ دستیار به پایان رسید. لطفاً دوباره تلاش کنید."))
        } catch (e: Exception) {
            Log.e(AI_TAG, "Brief drafting failed", e)
            Result.failure(e)
        }
    }

    // Moment 2 (PDF Page 25): Check delivery count & note against agreed criteria
    suspend fun checkDeliveryConsistency(
        task: TaskRecord,
        deliveryNote: String,
        deliveredCount: Int
    ): Result<AiDeliveryCheckResult> {
        val prompt = """
            تو دستیار کمکی بررسی تحویل در «ورکی» هستی.
            فقط نبود فایل یا مغایرت تعداد را گزارش بده و هرگز دربارهٔ رد کیفیت یا حق دریافت پول تصمیم نگیر.
            عنوان کار: ${task.title}
            نوع تعهد: ${task.commitmentEnum.labelFa}
            تعداد مورد انتظار: ${task.expectedCount}
            تعداد تحویلی: $deliveredCount
            معیار پذیرش توافقی: ${task.acceptanceCriteria}
            توضیح تحویل مجری: $deliveryNote
            پاسخ را کوتاه و فارسی تولید کن.
        """.trimIndent()

        return try {
            val jsonString = runWithFallback(primaryDeliveryModel, fallbackDeliveryModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (jsonString.isBlank()) return Result.failure(IllegalStateException("پاسخ خالی دریافت شد."))
            val json = JSONObject(jsonString)
            val mArr = json.optJSONArray("mismatches")
            val mismatches = if (mArr != null) {
                (0 until mArr.length()).mapNotNull { mArr.optString(it).takeIf(String::isNotBlank) }
            } else emptyList()
            Result.success(
                AiDeliveryCheckResult(
                    statusLabel = json.optString("statusLabel", "بررسی کمکی انجام شد"),
                    mismatches = mismatches,
                    reminderNote = json.optString("reminderNote", "تصمیم نهایی پذیرش با بررسی انسانی است.")
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Delivery check timed out", e)
            Result.failure(Exception("زمان بررسی تحویل به پایان رسید."))
        } catch (e: Exception) {
            Log.e(AI_TAG, "Delivery check failed", e)
            Result.failure(e)
        }
    }

    // Moment 3 (PDF Page 25): Neutral dispute timeline & clause summary for human reviewer
    suspend fun summarizeDisputeNeutrally(
        task: TaskRecord,
        scenario: DisputeScenario,
        evidenceSummary: String
    ): Result<String> {
        val prompt = """
            تو دستیار خلاصه‌ساز بی‌طرف پروندهٔ اختلاف در «ورکی» هستی.
            خط قرمز: هیچ حکمی صادر نکن و در مورد پرداخت یا تعلیق تصمیم نگیر؛ فقط خط زمانی و بندهای مرتبط را در ۳ تا ۵ خط کوتاه و کاملاً بی‌طرف فارسی برای داور انسانی خلاصه کن.
            عنوان کار: ${task.title}
            نسخهٔ فعال توافق: ${task.versionNumber}
            مبلغ فعال: ${task.grossFeeToman} تومان
            سناریو: ${scenario.labelFa}
            مدرک لازم طبق سند: ${scenario.requiredProofFa}
            بند استثنا: ${task.exceptionPolicy}
            گزارش کاربر: $evidenceSummary
        """.trimIndent()

        return try {
            val text = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (text.isBlank()) Result.failure(IllegalStateException("خلاصه‌ای تولید نشد."))
            else Result.success(text.trim())
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Dispute summary timed out", e)
            Result.failure(Exception("زمان خلاصه‌سازی اختلاف به پایان رسید."))
        } catch (e: Exception) {
            Log.e(AI_TAG, "Dispute summary failed", e)
            Result.failure(e)
        }
    }
}
