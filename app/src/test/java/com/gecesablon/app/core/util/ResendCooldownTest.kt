package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian unit murni dan deterministik untuk [ResendCooldown].
 */
class ResendCooldownTest {

    @Test
    fun `remainingSeconds menghitung sisa detik tepat dan membulatkan ke atas untuk sisa milidetik`() {
        val now = 1_700_000_000_000L
        assertEquals(60, ResendCooldown.remainingSeconds(now, now + 60_000L))
        assertEquals(1, ResendCooldown.remainingSeconds(now, now + 1L))
        assertEquals(1, ResendCooldown.remainingSeconds(now, now + 1_000L))
        assertEquals(2, ResendCooldown.remainingSeconds(now, now + 1_001L))
        assertFalse(ResendCooldown.canResend(now, now + 5_000L))
    }

    @Test
    fun `remainingSeconds mengembalikan 0 dan canResend true saat waktu habis atau lewat`() {
        val now = 1_700_000_000_000L
        assertEquals(0, ResendCooldown.remainingSeconds(now, now))
        assertEquals(0, ResendCooldown.remainingSeconds(now, now - 10_000L))
        assertTrue(ResendCooldown.canResend(now, now))
        assertTrue(ResendCooldown.canResend(now, now - 1L))
    }

    @Test
    fun `targetEpochMillisFromDelay menghitung timestamp target dengan aman`() {
        val now = 1_700_000_000_000L
        assertEquals(now + 60_000L, ResendCooldown.targetEpochMillisFromDelay(now, 60))
        assertEquals(now, ResendCooldown.targetEpochMillisFromDelay(now, 0))
        assertEquals(now, ResendCooldown.targetEpochMillisFromDelay(now, -5))
    }
}
