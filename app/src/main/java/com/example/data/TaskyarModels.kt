package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

enum class ExecutionMode(val labelFa: String, val badgeHint: String) {
    ONLINE("آنلاین", "فایل قابل بررسی"),
    IN_PERSON("حضوری", "گزارش هر مراجعه"),
    HYBRID("ترکیبی", "هر مرحله با دستمزد جدا");

    companion object {
        fun fromRaw(raw: String): ExecutionMode =
            entries.firstOrNull { it.name == raw } ?: ONLINE
    }
}

enum class CommitmentType(val labelFa: String, val shortHint: String) {
    OUTCOME("نتیجه", "تحویل فایل یا خروجی مطابق آزمون پذیرش"),
    TIME_PRESENCE("زمان و حضور", "حضور و انجام تمرین یا شیفت مشخص"),
    DOCUMENTED_EFFORT("تلاش مستند", "گزارش ثبت‌شده حتی اگر نتیجه «ناموجود» باشد"),
    DISCOVERY("مرحلهٔ شناخت", "برآورد و نمونهٔ اولیه؛ ادامه اختیاری است");

    companion object {
        fun fromRaw(raw: String): CommitmentType =
            entries.firstOrNull { it.name == raw } ?: OUTCOME
    }
}

enum class RiskLevel(val labelFa: String, val policyFa: String) {
    GREEN("سبز", "کنترل پایه و معیار تحویل"),
    YELLOW("زرد", "رضایت محل، حداقل دسترسی و امکان توقف"),
    ORANGE("نارنجی", "توقف انتشار تا بررسی انسانی و صلاحیت ویژه"),
    RED("قرمز", "رد درخواست (تقلب، نظر جعلی، رمز یک‌بارمصرف یا اجارهٔ حساب)");

    companion object {
        fun fromRaw(raw: String): RiskLevel =
            entries.firstOrNull { it.name == raw } ?: GREEN
    }
}

enum class ExecutionStatus(val labelFa: String, val stepIndex: Int) {
    DRAFT("پیش‌نویس و بررسی", 0),
    PUBLISHED("انتشار و انتخاب", 1),
    READY_TO_START("آمادهٔ شروع", 2),
    IN_PROGRESS("در حال اجرا", 3),
    DELIVERY_REVIEW("تحویل و بررسی", 4),
    ACCEPTED("پذیرفته‌شده", 5),
    CLOSED("بسته", 6);

    companion object {
        fun fromRaw(raw: String): ExecutionStatus =
            entries.firstOrNull { it.name == raw } ?: DRAFT
    }
}

enum class PaymentStatus(val labelFa: String) {
    PENDING("در انتظار پرداخت"),
    FUNDED("تأمین وجه"),
    READY_TO_SETTLE("قابل تسویه"),
    SUBMITTED("ارسال برای تسویه"),
    CONFIRMED("واریز تأییدشده"),
    DISPUTED("مورد اختلاف");

    companion object {
        fun fromRaw(raw: String): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class BranchStatus(val labelFa: String) {
    PENDING("در انتظار مراجعه"),
    AVAILABLE("موجود"),
    UNAVAILABLE("ناموجود (تحویل معتبر)"),
    CLOSED_UNEXPECTED("تعطیل برخلاف هماهنگی"),
    ACCEPTED("تأیید شده"),
    DISPUTED("مورد اختلاف");

    companion object {
        fun fromRaw(raw: String): BranchStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class DisputeScenario(val labelFa: String, val requiredProofFa: String, val decisionFa: String) {
    BUYER_SILENT("خریدار بعد از تحویل ساکت است", "زمان تحویل معتبر و دسترسی خریدار", "یادآوری ۲۴ ساعته و ارجاع به بررسی تا ساعت ۴۸"),
    TASTE_CHANGE("«از طرح خوشم نیامد»", "نمونهٔ مرجع و بندهای اصلاح", "عدم تطابق به اصلاح؛ تغییر سلیقه درخواست پولی تازه است"),
    EXECUTOR_NO_SHOW("مجری نیامد", "تأیید زمان، پیام و فرصت تماس", "پیشنهاد جانشین یا لغو با بررسی علت پیش از اثر بر سابقه"),
    HOST_CLOSED("میزبان در را باز نکرد", "هماهنگی قبلی و تلاش تماس", "اجرای بند مراجعهٔ ناموفق در صورت توافق قبلی"),
    PARTIAL_WORK("بخشی از کار ناقص است", "خروجی‌های تفکیک‌شده و قیمت هر بخش", "پذیرش بخش سالم و بازبینی فقط بخش ناقص"),
    MIDWAY_CANCEL("لغو در میانهٔ کار", "نسخهٔ توافق و آخرین تحویل", "تسویهٔ مراحل پذیرفته‌شده و مخارج مجاز مستند"),
    UNSAFE_BEHAVIOR("تهدید یا رفتار ناامن", "گزارش محرمانه و شواهد در دسترس", "توقف فوری و قطع ارتباط پیش از هر امتیازدهی");

    companion object {
        fun fromRaw(raw: String): DisputeScenario =
            entries.firstOrNull { it.name == raw } ?: PARTIAL_WORK
    }
}

enum class TaskTemplateKey(
    val titleFa: String,
    val shortTitleFa: String,
    val categoryFa: String,
    val mode: ExecutionMode,
    val commitment: CommitmentType,
    val complexity: Int,
    val risk: RiskLevel,
    val defaultGrossFee: Int,
    val defaultMinutes: Int,
    val defaultPersonalExpense: Int,
    val defaultPassThrough: Int,
    val defaultSummary: String,
    val defaultInputs: String,
    val defaultAcceptance: String,
    val defaultOutOfScope: String,
    val defaultDeadline: String,
    val defaultAccessRights: String,
    val defaultException: String,
    val defaultLocation: String,
    val defaultExpectedCount: Int
) {
    PRODUCT_FILE(
        titleFa = "آماده‌سازی فایل فروش ۲۰ محصول",
        shortTitleFa = "فایل فروش ۲۰ کالا",
        categoryFa = "فروشگاه",
        mode = ExecutionMode.ONLINE,
        commitment = CommitmentType.OUTCOME,
        complexity = 1,
        risk = RiskLevel.GREEN,
        defaultGrossFee = 350_000,
        defaultMinutes = 90,
        defaultPersonalExpense = 8_000,
        defaultPassThrough = 0,
        defaultSummary = "۲۰ محصول با شناسه، نام، قیمت به تومان و دسته طبق فایل نمونه آمادهٔ بارگذاری شوند.",
        defaultInputs = "فایل خام و فهرست دسته‌های مجاز تا ساعت ۱۶.",
        defaultAcceptance = "شناسه تکراری صفر، دسته‌ها مجاز، قیمت مطابق ورودی و باز شدن در قالب نمونه.",
        defaultOutOfScope = "نوشتن توضیح فروش، عکاسی، ورود به پنل سایت و انتشار.",
        defaultDeadline = "امروز تا ساعت ۲۰",
        defaultAccessRights = "بدون نشر نمونه‌کار؛ حذف فایل پس از تسویه.",
        defaultException = "دادهٔ نامعلوم حدس زده نمی‌شود؛ اگر ورودی ناقص باشد فقط بخش وابسته متوقف می‌شود.",
        defaultLocation = "",
        defaultExpectedCount = 20
    ),
    STORE_PHOTO(
        titleFa = "عکس محصول در فروشگاه هماهنگ‌شده",
        shortTitleFa = "عکاسی فروشگاه",
        categoryFa = "فروشگاه",
        mode = ExecutionMode.IN_PERSON,
        commitment = CommitmentType.OUTCOME,
        complexity = 2,
        risk = RiskLevel.YELLOW,
        defaultGrossFee = 600_000,
        defaultMinutes = 120,
        defaultPersonalExpense = 55_000,
        defaultPassThrough = 0,
        defaultSummary = "۲۰ عکس از ۱۰ کالا از دو زاویه همراه با شناسهٔ هر کالا در فروشگاه هماهنگ‌شده.",
        defaultInputs = "رضایت کتبی محل و آماده‌بودن کالاها روی میز عکاسی.",
        defaultAcceptance = "۲۰ فایل واضح، نام‌گذاری‌شده با شناسهٔ کالا و بدون چهرهٔ مشتریان.",
        defaultOutOfScope = "تدوین گرافیکی و وارد کردن فایل در پنل فروش.",
        defaultDeadline = "فردا بازهٔ ۱۰ تا ۱۲",
        defaultAccessRights = "استفادهٔ انحصاری فروشگاه؛ بدون عکس از چهرهٔ افراد.",
        defaultException = "در صورت نبود رضایت محل، حق توقف و تسویهٔ مراجعهٔ ناموفق فعال است.",
        defaultLocation = "محدودهٔ مرکزی (نشانی دقیق پس از توافق)",
        defaultExpectedCount = 20
    ),
    SUBTITLE(
        titleFa = "زیرنویس ویدئوی ۸ دقیقه‌ای",
        shortTitleFa = "زیرنویس ویدئو",
        categoryFa = "زبان و محتوا",
        mode = ExecutionMode.ONLINE,
        commitment = CommitmentType.OUTCOME,
        complexity = 1,
        risk = RiskLevel.GREEN,
        defaultGrossFee = 320_000,
        defaultMinutes = 75,
        defaultPersonalExpense = 5_000,
        defaultPassThrough = 0,
        defaultSummary = "تولید فایل زیرنویس زمان‌بندی‌شده (SRT) دقیق برای یک ویدئوی ۸ دقیقه‌ای.",
        defaultInputs = "فایل ویدئو و واژه‌نامهٔ اختیاری اصطلاحات تخصصی.",
        defaultAcceptance = "هم‌زمانی دقیق با صدا، بدون غلط املایی و بازشدن سالم فایل SRT.",
        defaultOutOfScope = "تدوین تصویر، گویندگی یا انتشار در شبکهٔ اجتماعی.",
        defaultDeadline = "تا فردا ساعت ۱۸",
        defaultAccessRights = "حذف فایل خام پس از پذیرش نهایی.",
        defaultException = "کیفیت نامناسب صدا در بخش‌های مشخص گزارش می‌شود.",
        defaultLocation = "",
        defaultExpectedCount = 1
    ),
    STOCK_CHECK(
        titleFa = "بررسی موجودی در ۳ شعبهٔ مجاز",
        shortTitleFa = "بررسی ۳ شعبه",
        categoryFa = "بازدید محلی",
        mode = ExecutionMode.IN_PERSON,
        commitment = CommitmentType.DOCUMENTED_EFFORT,
        complexity = 3,
        risk = RiskLevel.YELLOW,
        defaultGrossFee = 360_000,
        defaultMinutes = 120,
        defaultPersonalExpense = 55_500,
        defaultPassThrough = 0,
        defaultSummary = "بررسی وضعیت موجودی یک مدل کالا در ۳ فروشگاه همکار هماهنگ‌شده. پاسخ «ناموجود» نیز تحویل معتبر است.",
        defaultInputs = "کد مدل، نامهٔ هماهنگی و دسترسی به فرم ثبت گزارش.",
        defaultAcceptance = "ثبت پاسخ هر شعبه (۱۲۰ هزار موجود/ناموجود و ۵۰ هزار تعطیل برخلاف هماهنگی).",
        defaultOutOfScope = "خرید، حمل کالا و تضمین موجودی روز بعد.",
        defaultDeadline = "امروز تا ساعت ۱۹",
        defaultAccessRights = "عکس از چهرهٔ مشتریان و ضبط پنهانی ممنوع است.",
        defaultException = "اختلاف یک شعبه، تسویهٔ دو شعبهٔ دیگر را متوقف نمی‌کند.",
        defaultLocation = "سه شعبهٔ هماهنگ‌شده در شهر",
        defaultExpectedCount = 3
    ),
    HYBRID_CATALOG(
        titleFa = "آماده‌سازی کامل کاتالوگ (۳ مرحله)",
        shortTitleFa = "کاتالوگ ۳ مرحله‌ای",
        categoryFa = "تولید مشترک",
        mode = ExecutionMode.HYBRID,
        commitment = CommitmentType.OUTCOME,
        complexity = 3,
        risk = RiskLevel.YELLOW,
        defaultGrossFee = 1_250_000,
        defaultMinutes = 240,
        defaultPersonalExpense = 60_000,
        defaultPassThrough = 200_000,
        defaultSummary = "زنجیرهٔ ۳ مرحله‌ای: ۱) عکاسی ۱۰ کالا، ۲) آماده‌سازی ۲۰ فایل مربعی، ۳) تولید فایل فروش.",
        defaultInputs = "رضایت فروشگاه، کالاهای آماده و فهرست قیمت.",
        defaultAcceptance = "تأیید مستقل هر مرحله و تسویهٔ مجزای سهم هر مجری.",
        defaultOutOfScope = "بارگذاری نهایی روی سایت فروشگاهی.",
        defaultDeadline = "طی ۳ روز کاری",
        defaultAccessRights = "انتقال فقط فایل‌های منتخب و شناسه به مرحلهٔ بعد؛ حفظ حریم پیام‌ها.",
        defaultException = "تأخیر در ورودی قیمت، ساعت مرحلهٔ سوم را شروع نمی‌کند.",
        defaultLocation = "فروشگاه + اجرای آنلاین مراحل ۲ و ۳",
        defaultExpectedCount = 3
    ),
    FREE_TASK(
        titleFa = "تسک آزاد شخصی",
        shortTitleFa = "تسک آزاد",
        categoryFa = "تسک آزاد",
        mode = ExecutionMode.ONLINE,
        commitment = CommitmentType.TIME_PRESENCE,
        complexity = 0,
        risk = RiskLevel.GREEN,
        defaultGrossFee = 200_000,
        defaultMinutes = 60,
        defaultPersonalExpense = 0,
        defaultPassThrough = 0,
        defaultSummary = "یک جلسهٔ ۶۰ دقیقه‌ای تمرین مصاحبه یا مرور فهرست شخصی با بازخورد مکتوب.",
        defaultInputs = "موضوع جلسه و فهرست سؤال‌ها یا فایل غیرمحرمانه.",
        defaultAcceptance = "حضور دوطرفه در بازهٔ توافقی و یادداشت بازخورد.",
        defaultOutOfScope = "تضمین قبولی در مصاحبه یا نتیجهٔ خارج از جلسه.",
        defaultDeadline = "زمان توافقی این هفته",
        defaultAccessRights = "بدون ضبط صدا مگر با رضایت صریح هر دو طرف.",
        defaultException = "تأخیر بیش از ۱۵ دقیقه طبق بند زمان و حضور بررسی می‌شود.",
        defaultLocation = "",
        defaultExpectedCount = 1
    );

    companion object {
        fun fromRaw(raw: String): TaskTemplateKey =
            entries.firstOrNull { it.name == raw } ?: FREE_TASK
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "کاربر ورکی",
    val executorLevel: Int = 1,
    val requesterLevel: Int = 1,
    val onTimeDeliveries: Int = 9,
    val recentTotalDeliveries: Int = 10,
    val repeatClients: Int = 2,
    val avgResponseHours: Int = 5,
    val settledInTimeCount: Int = 7,
    val availableUntilHour: Int = 20,
    val minHourlyToman: Long = 100_000L,
    val skills: List<String> = listOf("فایل فروش", "اکسل", "زیرنویس"),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TaskRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val templateKey: String = TaskTemplateKey.PRODUCT_FILE.name,
    val category: String = "فروشگاه",
    val executionMode: String = ExecutionMode.ONLINE.name,
    val commitmentType: String = CommitmentType.OUTCOME.name,
    val complexityLevel: Int = 1,
    val riskLevel: String = RiskLevel.GREEN.name,
    val executionStatus: String = ExecutionStatus.PUBLISHED.name,
    val paymentStatus: String = PaymentStatus.PENDING.name,
    val hasOpenDispute: Boolean = false,
    val summary: String = "",
    val acceptanceCriteria: String = "",
    val inputsProvided: String = "",
    val outOfScope: String = "",
    val deadlineText: String = "",
    val estimatedMinutes: Int = 90,
    val revisionRounds: Int = 1,
    val accessRights: String = "",
    val exceptionPolicy: String = "",
    val locationArea: String = "",
    val grossFeeToman: Int = 350_000,
    val passThroughExpenseToman: Int = 0,
    val commissionPercent: Int = 12,
    val personalExpenseToman: Int = 0,
    val versionNumber: Int = 1,
    val pendingChangeNote: String = "",
    val pendingChangeFeeToman: Int = 0,
    val pendingChangeMinutes: Int = 0,
    val parentTaskId: String = "",
    val stageSummary: String = "",
    val deliveryNote: String = "",
    val deliveryCount: Int = 0,
    val expectedCount: Int = 1,
    val nextActionLabel: String = "جزئیات و توافق",
    val roleContext: String = "REQUESTER",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: ExecutionMode get() = ExecutionMode.fromRaw(executionMode)
    val commitmentEnum: CommitmentType get() = CommitmentType.fromRaw(commitmentType)
    val riskEnum: RiskLevel get() = RiskLevel.fromRaw(riskLevel)
    val executionEnum: ExecutionStatus get() = ExecutionStatus.fromRaw(executionStatus)
    val paymentEnum: PaymentStatus get() = PaymentStatus.fromRaw(paymentStatus)
    val templateEnum: TaskTemplateKey get() = TaskTemplateKey.fromRaw(templateKey)

    val commissionToman: Int
        get() = (grossFeeToman * commissionPercent) / 100

    val executorNetToman: Int
        get() = (grossFeeToman - commissionToman).coerceAtLeast(0)

    val executorTotalReceiveToman: Int
        get() = executorNetToman + passThroughExpenseToman

    val buyerTotalPayToman: Int
        get() = grossFeeToman + passThroughExpenseToman

    val netAfterPersonalExpenseToman: Int
        get() = (executorNetToman - personalExpenseToman).coerceAtLeast(0)

    val netHourlyToman: Int
        get() {
            val hours = (estimatedMinutes / 60.0).coerceAtLeast(0.25)
            return (netAfterPersonalExpenseToman / hours).toInt()
        }

    fun toAgreementCopyText(): String = buildString {
        appendLine("【توافق‌نامه ورکی — نسخهٔ $versionNumber】")
        appendLine("عنوان: $title (${modeEnum.labelFa} • ${commitmentEnum.labelFa})")
        appendLine()
        appendLine("۱. درخواست:")
        appendLine("تا «$deadlineText»، ${if (locationArea.isNotBlank()) "در «$locationArea»" else "به‌صورت آنلاین"} خروجی مشخص را می‌خواهم: $summary")
        appendLine("ورودی‌ها: $inputsProvided")
        appendLine("موارد بیرون از تعهد: $outOfScope")
        appendLine()
        appendLine("۲. پذیرش:")
        appendLine("معیار پذیرش: $acceptanceCriteria")
        appendLine("نوبت اصلاح داخل قیمت: $revisionRounds")
        appendLine("استثناها: $exceptionPolicy")
        appendLine()
        appendLine("۳. پول و دسترسی:")
        appendLine("دستمزد: ${formatToman(grossFeeToman)} | مخارج عبوری: ${formatToman(passThroughExpenseToman)}")
        appendLine("کارمزد ($commissionPercent٪): ${formatToman(commissionToman)} | دریافتی خالص مجری: ${formatToman(executorNetToman)}")
        appendLine("حقوق و دسترسی: $accessRights")
        appendLine("وضعیت اجرا: ${executionEnum.labelFa} | وضعیت پول: ${paymentEnum.labelFa}")
    }
}

@Keep
@IgnoreExtraProperties
data class TaskBranch(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val responsibleName: String = "",
    val status: String = BranchStatus.PENDING.name,
    val evidenceNote: String = "",
    val feeToman: Int = 120_000,
    val paymentStatus: String = PaymentStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: BranchStatus get() = BranchStatus.fromRaw(status)
    val paymentEnum: PaymentStatus get() = PaymentStatus.fromRaw(paymentStatus)
}

@Keep
@IgnoreExtraProperties
data class AgreementRevision(
    @DocumentId val id: String = "",
    val userId: String = "",
    val versionNumber: Int = 1,
    val feeToman: Int = 0,
    val estimatedMinutes: Int = 60,
    val changeReason: String = "",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DisputeRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val taskId: String = "",
    val taskTitle: String = "",
    val scenario: String = DisputeScenario.PARTIAL_WORK.name,
    val severity: String = "STANDARD",
    val evidenceSummary: String = "",
    val aiNeutralSummary: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val scenarioEnum: DisputeScenario get() = DisputeScenario.fromRaw(scenario)
}

@Keep
@IgnoreExtraProperties
data class ProposalFeedback(
    @DocumentId val id: String = "",
    val userId: String = "",
    val taskTitle: String = "",
    val actionType: String = "SKIPPED",
    val reason: String = "",
    val proposedFeeToman: Int = 0,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class MarketplaceOpportunity(
    val key: String,
    val title: String,
    val summary: String,
    val category: String,
    val mode: ExecutionMode,
    val commitment: CommitmentType,
    val estimatedMinutes: Int,
    val deadlineHour: Int,
    val deadlineLabel: String,
    val grossFeeToman: Int,
    val passThroughExpenseToman: Int,
    val personalExpenseToman: Int,
    val commissionPercent: Int,
    val isNewcomerSlot: Boolean,
    val requesterEvidence: String,
    val templateKey: TaskTemplateKey
) {
    val commissionToman: Int get() = (grossFeeToman * commissionPercent) / 100
    val netReceiveToman: Int get() = (grossFeeToman - commissionToman).coerceAtLeast(0)
    val netHourlyToman: Int
        get() {
            val hours = (estimatedMinutes / 60.0).coerceAtLeast(0.25)
            return ((netReceiveToman - personalExpenseToman).coerceAtLeast(0) / hours).toInt()
        }
}

val ReferenceOpportunities: List<MarketplaceOpportunity> = listOf(
    MarketplaceOpportunity(
        key = "opp_product_file",
        title = "آماده‌سازی فایل فروش ۲۰ محصول",
        summary = "۲۰ ردیف محصول با شناسه یکتا، دسته مجاز و قیمت به تومان طبق قالب نمونه. دادهٔ نامعلوم حدس زده نمی‌شود.",
        category = "فروشگاه",
        mode = ExecutionMode.ONLINE,
        commitment = CommitmentType.OUTCOME,
        estimatedMinutes = 90,
        deadlineHour = 20,
        deadlineLabel = "تحویل تا ساعت ۲۰",
        grossFeeToman = 350_000,
        passThroughExpenseToman = 0,
        personalExpenseToman = 8_000,
        commissionPercent = 12,
        isNewcomerSlot = true,
        requesterEvidence = "۸ تحویل اخیر • پاسخ میانگین ۵ ساعت • ۷ تسویه به‌موقع",
        templateKey = TaskTemplateKey.PRODUCT_FILE
    ),
    MarketplaceOpportunity(
        key = "opp_stock_3_branches",
        title = "بررسی موجودی در ۳ شعبهٔ مجاز",
        summary = "مراجعه به ۳ فروشگاه هماهنگ‌شده و ثبت وضعیت موجود/ناموجود در فرم. پاسخ «ناموجود» هم تحویل معتبر است.",
        category = "بازدید محلی",
        mode = ExecutionMode.IN_PERSON,
        commitment = CommitmentType.DOCUMENTED_EFFORT,
        estimatedMinutes = 120,
        deadlineHour = 19,
        deadlineLabel = "تحویل تا ساعت ۱۹",
        grossFeeToman = 360_000,
        passThroughExpenseToman = 0,
        personalExpenseToman = 55_500,
        commissionPercent = 12,
        isNewcomerSlot = false,
        requesterEvidence = "خوش‌حساب • ۵ تسویهٔ موفق • رضایت محل آماده",
        templateKey = TaskTemplateKey.STOCK_CHECK
    ),
    MarketplaceOpportunity(
        key = "opp_subtitle_8min",
        title = "زیرنویس ویدئوی ۸ دقیقه‌ای",
        summary = "تولید فایل SRT زمان‌بندی‌شده همراه با بررسی املایی. مناسب انجام سریع با لپ‌تاپ در خانه.",
        category = "زبان و محتوا",
        mode = ExecutionMode.ONLINE,
        commitment = CommitmentType.OUTCOME,
        estimatedMinutes = 75,
        deadlineHour = 22,
        deadlineLabel = "تحویل تا ساعت ۲۲",
        grossFeeToman = 320_000,
        passThroughExpenseToman = 0,
        personalExpenseToman = 5_000,
        commissionPercent = 12,
        isNewcomerSlot = false,
        requesterEvidence = "پرتکرار • ۱۲ پروندهٔ بسته • پاسخ میانگین ۳ ساعت",
        templateKey = TaskTemplateKey.SUBTITLE
    ),
    MarketplaceOpportunity(
        key = "opp_store_photo",
        title = "عکس محصول در فروشگاه هماهنگ‌شده",
        summary = "۲۰ عکس از ۱۰ کالا از دو زاویه با شناسهٔ کالا. همراه با امکان ساخت کار مرحلهٔ دوم با همین خروجی.",
        category = "فروشگاه",
        mode = ExecutionMode.IN_PERSON,
        commitment = CommitmentType.OUTCOME,
        estimatedMinutes = 120,
        deadlineHour = 17,
        deadlineLabel = "بازهٔ ۱۵ تا ۱۷",
        grossFeeToman = 600_000,
        passThroughExpenseToman = 200_000,
        personalExpenseToman = 55_000,
        commissionPercent = 12,
        isNewcomerSlot = false,
        requesterEvidence = "اولین سفارش • پرداخت تأمین‌شده • رضایت محل تأیید",
        templateKey = TaskTemplateKey.STORE_PHOTO
    ),
    MarketplaceOpportunity(
        key = "opp_hybrid_catalog",
        title = "مرحلهٔ ۲: آماده‌سازی ۲۰ فایل مربعی",
        summary = "ادامهٔ زنجیرهٔ عکاسی: فقط فایل‌های تأییدشده منتقل شده‌اند. تغییر سایز، حجم و نام‌گذاری استاندارد.",
        category = "تولید مشترک",
        mode = ExecutionMode.HYBRID,
        commitment = CommitmentType.OUTCOME,
        estimatedMinutes = 60,
        deadlineHour = 21,
        deadlineLabel = "تحویل تا ساعت ۲۱",
        grossFeeToman = 300_000,
        passThroughExpenseToman = 0,
        personalExpenseToman = 0,
        commissionPercent = 12,
        isNewcomerSlot = true,
        requesterEvidence = "مرحلهٔ ۱ تأیید و تسویه شده • ورودی آماده",
        templateKey = TaskTemplateKey.HYBRID_CATALOG
    )
)

fun formatToman(amount: Int): String = "${formatNumberFa(amount.toLong())} تومان"

fun formatToman(amount: Long): String = "${formatNumberFa(amount)} تومان"

fun formatCompactToman(amount: Int): String {
    val absVal = kotlin.math.abs(amount)
    val sign = if (amount < 0) "−" else ""
    return when {
        absVal >= 1_000_000 -> {
            val m = absVal / 1_000_000.0
            val formatted = if (absVal % 1_000_000 == 0) "${absVal / 1_000_000}" else String.format(Locale.US, "%.2f", m).trimEnd('0').trimEnd('.')
            "$sign${toPersianDigits(formatted)} م"
        }
        absVal >= 1_000 -> "$sign${toPersianDigits((absVal / 1_000).toString())} هزار"
        else -> "$sign${toPersianDigits(absVal.toString())} ت"
    }
}

fun formatNumberFa(value: Long): String {
    val nf = NumberFormat.getIntegerInstance(Locale("fa", "IR"))
    return nf.format(value)
}

fun toPersianDigits(input: String): String {
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return buildString {
        input.forEach { ch ->
            if (ch in '0'..'9') append(persianDigits[ch - '0']) else append(ch)
        }
    }
}

fun executorLevelLabel(level: Int): String = when (level) {
    0 -> "شروع (۰)"
    1 -> "مستقل (۱)"
    2 -> "باتجربه (۲)"
    3 -> "راهبر (۳)"
    4 -> "ارزیاب (۴)"
    else -> "شروع (۰)"
}

fun requesterLevelLabel(level: Int): String = when (level) {
    0 -> "اولین سفارش"
    1 -> "خوش‌حساب"
    2 -> "پرتکرار"
    3 -> "سازمانی"
    else -> "اولین سفارش"
}

fun complexityLabel(level: Int): String = when (level) {
    0 -> "۰ • ریزکار"
    1 -> "۱ • مستقل"
    2 -> "۲ • چندمرحله‌ای"
    3 -> "۳ • چندنفره"
    else -> "۴ • وابسته و تکراری"
}
