package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian unit untuk [OtpAttemptRules] (counter OTP_INVALID ke-5 membatalkan kode & reset).
 */
class OtpAttemptRulesTest {

    @Test
    fun `empat percobaan pertama belum membatalkan kode dan percobaan kelima membatalkan`() {
        var count = 0
        for (i in 1..4) {
            val outcome = OtpAttemptRules.onInvalidOtp(count)
            count = outcome.nextCount
            assertEquals(i, count)
            assertFalse(outcome.isCancelled)
        }
        val fifth = OtpAttemptRules.onInvalidOtp(count)
        assertEquals(5, fifth.nextCount)
        assertTrue(fifth.isCancelled)
    }

    @Test
    fun `reset mengembalikan counter ke nol`() {
        val afterReset = OtpAttemptRules.reset()
        assertEquals(0, afterReset)
        val next = OtpAttemptRules.onInvalidOtp(afterReset)
        assertEquals(1, next.nextCount)
        assertFalse(next.isCancelled)
    }
}
