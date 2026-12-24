package com.example

import com.example.data.ExecutionStatus
import com.example.ui.state.AccountRole
import com.example.ui.state.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FrontendPreferencesTest {

    @Test
    fun accountRole_mapsBothPerspectivesCleanly() {
        assertEquals(AccountRole.EMPLOYER, AccountRole.fromRaw("REQUESTER"))
        assertEquals(AccountRole.EMPLOYER, AccountRole.fromRaw("EMPLOYER"))
        assertEquals(AccountRole.EMPLOYEE, AccountRole.fromRaw("EXECUTOR"))
        assertEquals(AccountRole.EMPLOYEE, AccountRole.fromRaw("EMPLOYEE"))
        assertEquals(AccountRole.EMPLOYER, AccountRole.fromRaw("UNKNOWN"))
        assertEquals(AccountRole.EMPLOYEE, AccountRole.EMPLOYER.opposite)
        assertEquals(AccountRole.EMPLOYER, AccountRole.EMPLOYEE.opposite)
    }

    @Test
    fun appSettings_formatsDigitsAndCompactCurrency() {
        val persianFull = AppSettings(persianDigits = true, compactAmounts = false)
        assertTrue(persianFull.formatMoney(350_000).contains("۳۵۰"))
        assertTrue(persianFull.formatMoney(350_000).contains("تومان"))

        val latinCompact = AppSettings(persianDigits = false, compactAmounts = true)
        assertEquals("350 هزار", latinCompact.formatMoney(350_000))
        assertEquals("1.25 م", latinCompact.formatMoney(1_250_000))

        val latinFull = AppSettings(persianDigits = false, compactAmounts = false)
        assertEquals("350,000 تومان", latinFull.formatMoney(350_000L))
    }

    @Test
    fun appSettings_masksLocationBeforeAgreementWhenEnabled() {
        val hidden = AppSettings(hideLocationBeforeAgreement = true)
        assertEquals(
            "محدودهٔ تقریبی محفوظ تا زمان توافق",
            hidden.displayLocation("میدان ونک", ExecutionStatus.PUBLISHED)
        )
        assertEquals(
            "میدان ونک",
            hidden.displayLocation("میدان ونک", ExecutionStatus.READY_TO_START)
        )

        val shown = AppSettings(hideLocationBeforeAgreement = false)
        assertEquals(
            "میدان ونک",
            shown.displayLocation("میدان ونک", ExecutionStatus.PUBLISHED)
        )
    }
}
