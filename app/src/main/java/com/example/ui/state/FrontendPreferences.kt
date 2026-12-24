package com.example.ui.state

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.ExecutionMode
import com.example.data.ExecutionStatus
import com.example.data.formatCompactToman
import com.example.data.formatToman
import com.example.data.toPersianDigits
import java.text.NumberFormat
import java.util.Locale

/**
 * Active frontend account perspective for Taskyar's dual-role single account.
 * Maps directly onto TaskRecord.roleContext ("REQUESTER" / "EXECUTOR").
 */
enum class AccountRole(
    val roleContext: String,
    val labelFa: String,
    val badgeFa: String,
    val subtitleFa: String,
    val activeHintFa: String
) {
    EMPLOYER(
        roleContext = "REQUESTER",
        labelFa = "کارفرما",
        badgeFa = "حالت کارفرما",
        subtitleFa = "سپردن کار، بررسی پیشنهاد و مدیریت تحویل‌ها",
        activeHintFa = "تمرکز بر پرونده‌های سپرده‌شده، تأیید نسخه‌ها و تسویهٔ به‌موقع"
    ),
    EMPLOYEE(
        roleContext = "EXECUTOR",
        labelFa = "مجری",
        badgeFa = "حالت مجری",
        subtitleFa = "کشف فرصت‌ها، اجرای مأموریت و کسب درآمد خالص",
        activeHintFa = "تمرکز بر درآمد خالص ساعتی، فرصت‌های هم‌تراز و تحویل مستند"
    );

    val opposite: AccountRole
        get() = if (this == EMPLOYER) EMPLOYEE else EMPLOYER

    companion object {
        fun fromRaw(raw: String?): AccountRole =
            entries.firstOrNull { it.name == raw || it.roleContext == raw } ?: EMPLOYER
    }
}

/**
 * Persisted frontend-only user preferences and local profile extras.
 * Never mutates Firestore backend schemas or security rules.
 */
@Immutable
data class AppSettings(
    val notifyTaskUpdates: Boolean = true,
    val notifyProposalAlerts: Boolean = true,
    val notifySettlementReminders: Boolean = true,
    val notifySafetyAlerts: Boolean = true,
    val compactAmounts: Boolean = false,
    val persianDigits: Boolean = true,
    val autoExpandEconomics: Boolean = false,
    val defaultExecutionMode: ExecutionMode = ExecutionMode.ONLINE,
    val hideLocationBeforeAgreement: Boolean = true,
    val reduceMotion: Boolean = false,
    val userBio: String = "فروشنده و متخصص آماده‌سازی فایل فروش و هماهنگی عکاسی محصول",
    val userCity: String = "تهران",
    val userPhoneHint: String = "تماس فقط پس از توافق دوطرفه"
) {
    fun toDisplayDigits(input: String): String =
        if (persianDigits) toPersianDigits(input) else toLatinDigits(input)

    fun formatMoney(amount: Int, forceFull: Boolean = false): String {
        val raw = if (!forceFull && compactAmounts) formatCompactToman(amount) else formatToman(amount)
        return toDisplayDigits(raw)
    }

    fun formatMoney(amount: Long, forceFull: Boolean = false): String {
        val clamped = amount.coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt()
        val raw = if (!forceFull && compactAmounts) {
            formatCompactToman(clamped)
        } else {
            val nf = NumberFormat.getIntegerInstance(Locale.US)
            "${nf.format(amount)} تومان"
        }
        return if (persianDigits) toPersianDigits(raw) else toLatinDigits(raw)
    }

    fun displayLocation(rawLocation: String, executionStatus: ExecutionStatus): String {
        val trimmed = rawLocation.trim()
        if (trimmed.isBlank()) return ""
        val isAgreed = executionStatus == ExecutionStatus.READY_TO_START ||
            executionStatus == ExecutionStatus.IN_PROGRESS ||
            executionStatus == ExecutionStatus.DELIVERY_REVIEW ||
            executionStatus == ExecutionStatus.ACCEPTED ||
            executionStatus == ExecutionStatus.CLOSED
        return if (hideLocationBeforeAgreement && !isAgreed) {
            "محدودهٔ تقریبی محفوظ تا زمان توافق"
        } else {
            trimmed
        }
    }
}

private fun toLatinDigits(input: String): String {
    val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val arabic = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return buildString(input.length) {
        input.forEach { ch ->
            val pIdx = persian.indexOf(ch)
            val aIdx = arabic.indexOf(ch)
            when {
                pIdx >= 0 -> append(('0' + pIdx))
                aIdx >= 0 -> append(('0' + aIdx))
                ch == '٬' -> append(',')
                else -> append(ch)
            }
        }
    }
}

val LocalAppSettings = staticCompositionLocalOf { AppSettings() }
val LocalAccountRole = staticCompositionLocalOf { AccountRole.EMPLOYER }
