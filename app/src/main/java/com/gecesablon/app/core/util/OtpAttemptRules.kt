package com.gecesablon.app.core.util

/**
 * Aturan murni penghitung percobaan OTP_INVALID di memori layar (tanpa persistensi/log).
 */
object OtpAttemptRules {
    const val MAX_INVALID_ATTEMPTS = 5

    data class AttemptOutcome(
        val nextCount: Int,
        val isCancelled: Boolean
    )

    fun onInvalidOtp(currentAttempts: Int): AttemptOutcome {
        val next = (currentAttempts + 1).coerceAtLeast(1)
        return AttemptOutcome(
            nextCount = next,
            isCancelled = next >= MAX_INVALID_ATTEMPTS
        )
    }

    fun reset(): Int = 0
}
