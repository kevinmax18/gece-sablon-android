package com.gecesablon.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pengujian unit murni untuk pemetaan kode error Tahap 10 pada [AuthErrorRules].
 */
class AuthErrorRulesTest {

    @Test
    fun `memetakan seluruh kode error bisnis Tahap 10 termasuk tanpa membedakan huruf besar kecil`() {
        assertEquals(
            AuthOtpErrorCode.EMAIL_NOT_VERIFIED,
            AuthErrorRules.mapServerError(403, "EMAIL_NOT_VERIFIED")
        )
        assertEquals(
            AuthOtpErrorCode.OTP_INVALID,
            AuthErrorRules.mapServerError(422, " otp_invalid ")
        )
        assertEquals(
            AuthOtpErrorCode.OTP_EXPIRED,
            AuthErrorRules.mapServerError(422, "OTP_EXPIRED")
        )
        assertEquals(
            AuthOtpErrorCode.OTP_TOO_MANY_ATTEMPTS,
            AuthErrorRules.mapServerError(429, "OTP_TOO_MANY_ATTEMPTS")
        )
        assertEquals(
            AuthOtpErrorCode.OTP_RESEND_TOO_SOON,
            AuthErrorRules.mapServerError(429, "OTP_RESEND_TOO_SOON")
        )
        assertEquals(
            AuthOtpErrorCode.EMAIL_SEND_FAILED,
            AuthErrorRules.mapServerError(503, "EMAIL_SEND_FAILED")
        )
    }

    @Test
    fun `status 429 tanpa kode spesifik dipetakan ke RATE_LIMITED`() {
        assertEquals(
            AuthOtpErrorCode.RATE_LIMITED,
            AuthErrorRules.mapServerError(429, null)
        )
        assertEquals(
            AuthOtpErrorCode.RATE_LIMITED,
            AuthErrorRules.mapServerError(429, "TOO_MANY_REQUESTS")
        )
    }

    @Test
    fun `kode atau status HTTP lain mengembalikan null agar ditangani pemeta umum`() {
        assertNull(AuthErrorRules.mapServerError(422, null))
        assertNull(AuthErrorRules.mapServerError(409, "CATEGORY_IN_USE"))
        assertNull(AuthErrorRules.mapServerError(500, null))
        assertNull(AuthErrorRules.mapServerError(503, null))
    }
}
