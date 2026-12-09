package com.gecesablon.app.core.network

import com.gecesablon.app.data.remote.dto.ApiEnvelope
import com.gecesablon.app.data.remote.dto.ApiErrorResponse
import com.gecesablon.app.data.remote.dto.ChangePasswordRequestDto
import com.gecesablon.app.data.remote.dto.UserDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class   ApiErrorMapperTest {

    @Test
    fun testMapHttpError401ReturnsSessionExpired() {
        val result = ApiErrorMapper.mapHttpError(401, ApiErrorResponse(message = "Unauthenticated."))
        assertEquals(MappedApiError.SessionExpired, result)
    }

    @Test
    fun testMapHttpError403ReturnsForbidden() {
        val result = ApiErrorMapper.mapHttpError(403, ApiErrorResponse(message = "Forbidden"))
        assertEquals(MappedApiError.Forbidden, result)
    }

    @Test
    fun testMapHttpError404ReturnsNotFound() {
        val result = ApiErrorMapper.mapHttpError(404, ApiErrorResponse(message = "Not found"))
        assertEquals(MappedApiError.NotFound, result)
    }

    @Test
    fun testMapHttpError409CategoryInUseIncludesProductCount() {
        val body = ApiErrorResponse(
            success = false,
            message = "Kategori masih digunakan.",
            code = "CATEGORY_IN_USE",
            productCount = 5
        )
        val result = ApiErrorMapper.mapHttpError(409, body)
        assertEquals(MappedApiError.CategoryInUse(5), result)
    }

    @Test
    fun testMapHttpError422MaxActiveSlidesReached() {
        val body = ApiErrorResponse(
            success = false,
            message = "Maksimal 6 slide aktif.",
            code = "MAX_ACTIVE_SLIDES_REACHED"
        )
        val result = ApiErrorMapper.mapHttpError(422, body)
        assertEquals(MappedApiError.MaxActiveSlidesReached, result)
    }

    @Test
    fun testMapHttpError422LaravelValidationMapsFields() {
        val body = ApiErrorResponse(
            message = "The given data was invalid.",
            errors = mapOf(
                "nama_workshop" to listOf("The nama workshop field is required."),
                "no_whatsapp" to listOf("Invalid phone.")
            )
        )
        val result = ApiErrorMapper.mapHttpError(422, body)
        assertEquals(MappedApiError.ValidationFailed(listOf("nama_workshop", "no_whatsapp")), result)
    }

    @Test
    fun testMapHttpError422ImageErrorMapsToInvalidOrLargeImage() {
        val body = ApiErrorResponse(
            message = "Validation failed",
            errors = mapOf("image" to listOf("The image must not be greater than 10240 kilobytes."))
        )
        val result = ApiErrorMapper.mapHttpError(422, body)
        assertEquals(MappedApiError.InvalidOrLargeImage, result)
    }

    @Test
    fun testMapHttpError413MapsToInvalidOrLargeImage() {
        val result = ApiErrorMapper.mapHttpError(413, null)
        assertEquals(MappedApiError.InvalidOrLargeImage, result)
    }

    @Test
    fun testMapHttpError500MapsToServerError() {
        val result = ApiErrorMapper.mapHttpError(500, null)
        assertEquals(MappedApiError.ServerError, result)
    }

    @Test
    fun testMapThrowableNetworkErrors() {
        assertEquals(MappedApiError.Timeout, ApiErrorMapper.mapThrowable(SocketTimeoutException("timeout")))
        assertEquals(MappedApiError.ConnectionRefused, ApiErrorMapper.mapThrowable(ConnectException("refused")))
        assertEquals(MappedApiError.UnknownHost, ApiErrorMapper.mapThrowable(UnknownHostException("host")))
        assertEquals(MappedApiError.NoConnection, ApiErrorMapper.mapThrowable(IOException("offline")))
    }

    @Test
    fun testMapPublicAuth401ReturnsInvalidCredentials() {
        val result = ApiErrorMapper.mapHttpError(
            httpCode = 401,
            body = ApiErrorResponse(message = "Unauthenticated."),
            isPublicAuthEndpoint = true
        )
        assertEquals(MappedApiError.InvalidCredentials, result)
    }

    @Test
    fun testMap403EmailNotVerifiedExtractsMaskedEmailAndResendAfter() {
        val body = ApiErrorResponse(
            success = false,
            code = "EMAIL_NOT_VERIFIED",
            data = buildJsonObject {
                put("email_masked", "b***@example.com")
                put("resend_after", 45)
            }
        )
        val result = ApiErrorMapper.mapHttpError(403, body, isPublicAuthEndpoint = true)
        assertEquals(MappedApiError.EmailNotVerified("b***@example.com", 45), result)
    }

    @Test
    fun testMapOtpErrorsAndRateLimit() {
        assertEquals(
            MappedApiError.OtpInvalid,
            ApiErrorMapper.mapHttpError(422, ApiErrorResponse(code = "OTP_INVALID"), true)
        )
        assertEquals(
            MappedApiError.OtpExpired,
            ApiErrorMapper.mapHttpError(422, ApiErrorResponse(code = "OTP_EXPIRED"), true)
        )
        assertEquals(
            MappedApiError.OtpTooManyAttempts,
            ApiErrorMapper.mapHttpError(429, ApiErrorResponse(code = "OTP_TOO_MANY_ATTEMPTS"), true)
        )
        assertEquals(
            MappedApiError.OtpResendTooSoon(30),
            ApiErrorMapper.mapHttpError(
                429,
                ApiErrorResponse(code = "OTP_RESEND_TOO_SOON", retryAfter = 30),
                true
            )
        )
        assertEquals(
            MappedApiError.RateLimited(null),
            ApiErrorMapper.mapHttpError(429, ApiErrorResponse(message = "Too Many Attempts."), true)
        )
        assertEquals(
            MappedApiError.RateLimited(45),
            ApiErrorMapper.mapHttpError(429, ApiErrorResponse(code = "RATE_LIMITED", retryAfter = 45), true)
        )
        assertEquals(
            MappedApiError.EmailSendFailed,
            ApiErrorMapper.mapHttpError(503, ApiErrorResponse(code = "EMAIL_SEND_FAILED"), true)
        )
    }

    @Test
    fun testMap422PasswordFieldOnPublicAuthReturnsWeakPasswordWhenNoErrorCodes() {
        val body = ApiErrorResponse(
            errors = mapOf("password" to listOf("The password must contain symbols."))
        )
        val result = ApiErrorMapper.mapHttpError(422, body, isPublicAuthEndpoint = true)
        assertEquals(MappedApiError.WeakPassword, result)
    }

    @Test
    fun testMap422WithErrorCodesPreservesErrorCodesEvenOnPublicAuth() {
        val codes = mapOf(
            "email" to listOf("unique"),
            "phone" to listOf("invalid_phone")
        )
        val body = ApiErrorResponse(
            errors = mapOf("email" to listOf("taken"), "phone" to listOf("bad")),
            errorCodes = codes
        )
        val result = ApiErrorMapper.mapHttpError(422, body, isPublicAuthEndpoint = true)
        assertEquals(MappedApiError.ValidationFailed(listOf("email", "phone"), codes), result)
    }

    @Test
    fun testMapValidationErrorCodesCoversAllFieldAndCodePairs() {
        val mapped = ApiErrorMapper.mapValidationErrorCodes(
            mapOf(
                "email" to listOf("unique"),
                "phone" to listOf("unique"),
                "no_whatsapp" to listOf("invalid_phone"),
                "name" to listOf("required"),
                "current_password" to listOf("current_password"),
                "password" to listOf("confirmed")
            )
        )
        assertEquals(ValidationErrorReason.EMAIL_UNIQUE, mapped["email"])
        assertEquals(ValidationErrorReason.PHONE_UNIQUE, mapped["phone"])
        assertEquals(ValidationErrorReason.INVALID_PHONE, mapped["no_whatsapp"])
        assertEquals(ValidationErrorReason.REQUIRED, mapped["name"])
        assertEquals(ValidationErrorReason.CURRENT_PASSWORD_INCORRECT, mapped["current_password"])
        assertEquals(ValidationErrorReason.PASSWORD_CONFIRMATION_MISMATCH, mapped["password_confirmation"])

        assertEquals(ValidationErrorReason.INVALID_EMAIL, ApiErrorMapper.mapValidationCode("email", "email"))
        assertEquals(ValidationErrorReason.STRONG_PASSWORD, ApiErrorMapper.mapValidationCode("password", "strong_password"))
        assertEquals(ValidationErrorReason.PASSWORD_SAME_AS_CURRENT, ApiErrorMapper.mapValidationCode("password", "same_as_current"))
        assertNull(ApiErrorMapper.mapValidationCode("unknown_field", "unknown_code"))
    }

    @Test
    fun testDeserializeMeDtoAndErrorCodesIncludingAbsentErrorCodes() {
        val meJson = """
            {
              "data": {
                "id": 7,
                "name": "Budi Sablon",
                "email": null,
                "phone": "081234567890",
                "role": "customer"
              }
            }
        """.trimIndent()
        val meEnvelope = ApiClient.json.decodeFromString<ApiEnvelope<UserDto>>(meJson)
        assertTrue(meEnvelope.success)
        assertEquals(7, meEnvelope.data?.id)
        assertEquals("Budi Sablon", meEnvelope.data?.name)
        assertNull(meEnvelope.data?.email)
        assertEquals("081234567890", meEnvelope.data?.phone)
        assertEquals("customer", meEnvelope.data?.role)

        val errWithCodesJson = """
            {
              "message": "Validation error",
              "errors": { "email": ["already taken"] },
              "error_codes": { "email": ["unique"] }
            }
        """.trimIndent()
        val errWithCodes = ApiClient.json.decodeFromString<ApiErrorResponse>(errWithCodesJson)
        assertEquals(mapOf("email" to listOf("unique")), errWithCodes.errorCodes)

        val errWithoutCodesJson = """
            {
              "message": "Validation error",
              "errors": { "name": ["required"] }
            }
        """.trimIndent()
        val errWithoutCodes = ApiClient.json.decodeFromString<ApiErrorResponse>(errWithoutCodesJson)
        assertNull(errWithoutCodes.errorCodes)

        val changeReqJson = ApiClient.json.encodeToString(
            ChangePasswordRequestDto("OldPass1!", "NewPass2@", "NewPass2@")
        )
        assertTrue(changeReqJson.contains("\"current_password\":\"OldPass1!\""))
        assertTrue(changeReqJson.contains("\"password\":\"NewPass2@\""))
        assertTrue(changeReqJson.contains("\"password_confirmation\":\"NewPass2@\""))
    }
}
