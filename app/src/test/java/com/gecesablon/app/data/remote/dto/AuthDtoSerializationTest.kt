package com.gecesablon.app.data.remote.dto

import com.gecesablon.app.core.network.ApiClient
import com.gecesablon.app.core.network.ApiErrorMapper
import com.gecesablon.app.core.network.MappedApiError
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Pengujian unit parsing DTO & payload error Tahap 10.
 */
class AuthDtoSerializationTest {

    private val json = ApiClient.json

    @Test
    fun `decode register envelope tanpa token menghasilkan OtpChallengeDataDto`() {
        val raw = """
            {
              "success": true,
              "message": "Pendaftaran berhasil.",
              "data": {
                "email_masked": "b***@example.com",
                "resend_after": 60
              }
            }
        """.trimIndent()

        val envelope = json.decodeFromString<ApiEnvelope<OtpChallengeDataDto>>(raw)
        assertEquals(true, envelope.success)
        assertNotNull(envelope.data)
        assertEquals("b***@example.com", envelope.data?.emailMasked)
        assertEquals(60, envelope.data?.resendAfter)
    }

    @Test
    fun `decode forgot password envelope menghasilkan ForgotPasswordResponseDataDto`() {
        val raw = """
            {
              "success": true,
              "message": "Jika email terdaftar, kode telah dikirim.",
              "data": {
                "resend_after": 60
              }
            }
        """.trimIndent()

        val envelope = json.decodeFromString<ApiEnvelope<ForgotPasswordResponseDataDto>>(raw)
        assertEquals(true, envelope.success)
        assertEquals(60, envelope.data?.resendAfter)
    }

    @Test
    fun `decode error 403 EMAIL_NOT_VERIFIED dan 429 OTP_RESEND_TOO_SOON`() {
        val raw403 = """
            {
              "success": false,
              "message": "Email belum terverifikasi.",
              "code": "EMAIL_NOT_VERIFIED",
              "data": {
                "email_masked": "a***@mail.com",
                "resend_after": 0
              }
            }
        """.trimIndent()
        val parsed403 = json.decodeFromString<ApiErrorResponse>(raw403)
        assertEquals(
            MappedApiError.EmailNotVerified("a***@mail.com", 0),
            ApiErrorMapper.mapHttpError(403, parsed403, isPublicAuthEndpoint = true)
        )

        val raw429 = """
            {
              "success": false,
              "code": "OTP_RESEND_TOO_SOON",
              "retry_after": 42
            }
        """.trimIndent()
        val parsed429 = json.decodeFromString<ApiErrorResponse>(raw429)
        assertEquals(
            MappedApiError.OtpResendTooSoon(42),
            ApiErrorMapper.mapHttpError(429, parsed429, isPublicAuthEndpoint = true)
        )
    }

    @Test
    fun `decode error dengan data array kosong tetap aman`() {
        val raw = """
            {
              "success": false,
              "code": "OTP_EXPIRED",
              "data": []
            }
        """.trimIndent()
        val parsed = json.decodeFromString<ApiErrorResponse>(raw)
        assertEquals(
            MappedApiError.OtpExpired,
            ApiErrorMapper.mapHttpError(422, parsed, isPublicAuthEndpoint = true)
        )
    }
}
