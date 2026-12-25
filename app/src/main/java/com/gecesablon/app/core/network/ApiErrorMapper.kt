package com.gecesablon.app.core.network

import com.gecesablon.app.core.util.AuthErrorRules
import com.gecesablon.app.core.util.AuthOtpErrorCode
import com.gecesablon.app.data.remote.dto.ApiErrorResponse
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.UnknownServiceException

/**
 * Representasi terstruktur dari error API tanpa menampilkan pesan mentah server.
 */
sealed class MappedApiError {
    data object SessionExpired : MappedApiError()
    data object InvalidCredentials : MappedApiError()
    data class EmailNotVerified(val emailMasked: String, val resendAfterSeconds: Int) : MappedApiError()
    data object OtpInvalid : MappedApiError()
    data object OtpExpired : MappedApiError()
    data object OtpTooManyAttempts : MappedApiError()
    data class OtpResendTooSoon(val retryAfterSeconds: Int) : MappedApiError()
    data object EmailSendFailed : MappedApiError()
    data class RateLimited(val retryAfterSeconds: Int? = null) : MappedApiError()
    data object WeakPassword : MappedApiError()
    data object Forbidden : MappedApiError()
    data object NotFound : MappedApiError()
    data class CategoryInUse(val productCount: Int) : MappedApiError()
    data class CategoryColorInUse(val productCount: Int) : MappedApiError()
    data class CategorySizeInUse(val productCount: Int) : MappedApiError()
    data class AccountHasActiveOrders(val activeOrderCount: Int) : MappedApiError()
    data object LastActivePrintSize : MappedApiError()
    data object MaxActiveSlidesReached : MappedApiError()
    data object InvalidOrLargeImage : MappedApiError()
    data class ValidationFailed(
        val fields: List<String>,
        val errorCodes: Map<String, List<String>> = emptyMap()
    ) : MappedApiError()
    data object ServerError : MappedApiError()
    data object Timeout : MappedApiError()
    data object CleartextBlocked : MappedApiError()
    data object ConnectionRefused : MappedApiError()
    data object UnknownHost : MappedApiError()
    data object NoConnection : MappedApiError()
    data class Unknown(val httpCode: Int? = null) : MappedApiError()
}

/**
 * Kategori alasan validasi kolom dari `error_codes` respons 422 (tanpa dependensi Android).
 */
enum class ValidationErrorReason {
    EMAIL_UNIQUE,
    PHONE_UNIQUE,
    PHONE_RESERVED,
    PHONE_IN_USE_BY_ACCOUNT,
    INVALID_PHONE,
    INVALID_EMAIL,
    REQUIRED,
    STRONG_PASSWORD,
    CURRENT_PASSWORD_INCORRECT,
    PASSWORD_SAME_AS_CURRENT,
    PASSWORD_SAME_AS_EMAIL,
    PASSWORD_CONFIRMATION_MISMATCH
}
/**
 * Pemetaan murni status HTTP, kode error bisnis Laravel, dan error jaringan ke [MappedApiError].
 * Tanpa dependensi Android agar dapat diuji secara deterministik dengan JUnit.
 */
object ApiErrorMapper {

    const val CODE_CATEGORY_IN_USE = "CATEGORY_IN_USE"
    const val CODE_CATEGORY_COLOR_IN_USE = "CATEGORY_COLOR_IN_USE"
    const val CODE_CATEGORY_SIZE_IN_USE = "CATEGORY_SIZE_IN_USE"
    const val CODE_ACCOUNT_HAS_ACTIVE_ORDERS = "ACCOUNT_HAS_ACTIVE_ORDERS"
    const val CODE_PHONE_RESERVED = "PHONE_RESERVED"
    const val CODE_PHONE_IN_USE_BY_ACCOUNT = "PHONE_IN_USE_BY_ACCOUNT"
    const val CODE_LAST_ACTIVE_PRINT_SIZE = "LAST_ACTIVE_PRINT_SIZE"
    const val CODE_MAX_ACTIVE_SLIDES_REACHED = "MAX_ACTIVE_SLIDES_REACHED"

    fun mapHttpError(
        httpCode: Int,
        body: ApiErrorResponse?,
        isPublicAuthEndpoint: Boolean = false
    ): MappedApiError {
        when (AuthErrorRules.mapServerError(httpCode, body?.code)) {
            AuthOtpErrorCode.EMAIL_NOT_VERIFIED -> {
                val obj = body?.data as? JsonObject
                val emailMasked = (obj?.get("email_masked") as? JsonPrimitive)?.content.orEmpty()
                val resendAfter = (obj?.get("resend_after") as? JsonPrimitive)?.intOrNull?.coerceAtLeast(0) ?: 0
                return MappedApiError.EmailNotVerified(emailMasked, resendAfter)
            }
            AuthOtpErrorCode.OTP_INVALID -> return MappedApiError.OtpInvalid
            AuthOtpErrorCode.OTP_EXPIRED -> return MappedApiError.OtpExpired
            AuthOtpErrorCode.OTP_TOO_MANY_ATTEMPTS -> return MappedApiError.OtpTooManyAttempts
            AuthOtpErrorCode.OTP_RESEND_TOO_SOON -> {
                return MappedApiError.OtpResendTooSoon((body?.retryAfter ?: 0).coerceAtLeast(0))
            }
            AuthOtpErrorCode.EMAIL_SEND_FAILED -> return MappedApiError.EmailSendFailed
            AuthOtpErrorCode.RATE_LIMITED -> {
                return MappedApiError.RateLimited(body?.retryAfter?.takeIf { it > 0 })
            }
            null -> Unit
        }

        val customCode = body?.code?.trim()?.uppercase()
        if (customCode == CODE_CATEGORY_IN_USE) {
            return MappedApiError.CategoryInUse(productCount = (body.productCount ?: 0).coerceAtLeast(0))
        }
        if (customCode == CODE_CATEGORY_COLOR_IN_USE) {
            return MappedApiError.CategoryColorInUse(productCount = (body.productCount ?: 0).coerceAtLeast(0))
        }
        if (customCode == CODE_CATEGORY_SIZE_IN_USE) {
            return MappedApiError.CategorySizeInUse(productCount = (body.productCount ?: 0).coerceAtLeast(0))
        }
        if (customCode == CODE_ACCOUNT_HAS_ACTIVE_ORDERS) {
            val count = extractActiveOrderCount(body)
            return MappedApiError.AccountHasActiveOrders(activeOrderCount = count)
        }
        if (customCode == CODE_PHONE_RESERVED) {
            val existingCodes = body.errorCodes.orEmpty()
            val merged = if (existingCodes.isNotEmpty()) {
                existingCodes
            } else {
                mapOf("phone" to listOf("phone_reserved"))
            }
            val fieldKeys = (body.errors?.keys.orEmpty() + merged.keys).distinct()
            return MappedApiError.ValidationFailed(fieldKeys, merged)
        }
        if (customCode == CODE_PHONE_IN_USE_BY_ACCOUNT) {
            val existingCodes = body.errorCodes.orEmpty()
            val merged = if (existingCodes.isNotEmpty()) {
                existingCodes
            } else {
                mapOf("no_whatsapp" to listOf("phone_in_use_by_account"))
            }
            val fieldKeys = (body.errors?.keys.orEmpty() + merged.keys).distinct()
            return MappedApiError.ValidationFailed(fieldKeys, merged)
        }
        if (customCode == CODE_LAST_ACTIVE_PRINT_SIZE) {
            return MappedApiError.LastActivePrintSize
        }
        if (customCode == CODE_MAX_ACTIVE_SLIDES_REACHED) {
            return MappedApiError.MaxActiveSlidesReached
        }

        return when (httpCode) {
            401 -> if (isPublicAuthEndpoint) MappedApiError.InvalidCredentials else MappedApiError.SessionExpired
            403 -> MappedApiError.Forbidden
            404 -> MappedApiError.NotFound
            409 -> {
                if (body?.productCount != null) {
                    MappedApiError.CategoryInUse(productCount = body.productCount.coerceAtLeast(0))
                } else {
                    MappedApiError.Unknown(httpCode)
                }
            }
            413 -> MappedApiError.InvalidOrLargeImage
            422 -> {
                val errorCodes = body?.errorCodes.orEmpty()
                val fieldKeys = (body?.errors?.keys.orEmpty() + errorCodes.keys).distinct()
                if (errorCodes.isNotEmpty()) {
                    MappedApiError.ValidationFailed(fieldKeys, errorCodes)
                } else if (isPublicAuthEndpoint && "password" in fieldKeys) {
                    MappedApiError.WeakPassword
                } else if (fieldKeys.size == 1 && fieldKeys.first() == "image") {
                    MappedApiError.InvalidOrLargeImage
                } else {
                    MappedApiError.ValidationFailed(fieldKeys)
                }
            }
            in 500..599 -> MappedApiError.ServerError
            else -> MappedApiError.Unknown(httpCode)
        }
    }

    fun mapValidationCode(field: String, code: String): ValidationErrorReason? {
        val normalizedField = field.trim().lowercase()
        val normalizedCode = code.trim().lowercase()
        return when (normalizedCode) {
            "unique" -> when (normalizedField) {
                "email" -> ValidationErrorReason.EMAIL_UNIQUE
                "phone", "no_hp", "no_whatsapp" -> ValidationErrorReason.PHONE_UNIQUE
                else -> null
            }
            "phone_reserved" -> ValidationErrorReason.PHONE_RESERVED
            "phone_in_use_by_account" -> ValidationErrorReason.PHONE_IN_USE_BY_ACCOUNT
            "invalid_phone" -> ValidationErrorReason.INVALID_PHONE
            "email" -> ValidationErrorReason.INVALID_EMAIL
            "required" -> ValidationErrorReason.REQUIRED
            "strong_password", "min", "max", "mixed_case", "letters", "numbers", "symbols" -> {
                if (normalizedField in setOf("password", "new_password", "password_confirmation")) {
                    ValidationErrorReason.STRONG_PASSWORD
                } else {
                    null
                }
            }
            "current_password" -> ValidationErrorReason.CURRENT_PASSWORD_INCORRECT
            "same_as_current", "different" -> ValidationErrorReason.PASSWORD_SAME_AS_CURRENT
            "same_as_email" -> ValidationErrorReason.PASSWORD_SAME_AS_EMAIL
            "confirmed", "same" -> ValidationErrorReason.PASSWORD_CONFIRMATION_MISMATCH
            else -> null
        }
    }

    fun mapValidationErrorCodes(
        errorCodes: Map<String, List<String>>
    ): Map<String, ValidationErrorReason> {
        if (errorCodes.isEmpty()) return emptyMap()
        val result = linkedMapOf<String, ValidationErrorReason>()
        for ((rawField, codes) in errorCodes) {
            val normalizedField = rawField.trim().lowercase()
            val reason = codes.firstNotNullOfOrNull { mapValidationCode(normalizedField, it) }
                ?: continue
            val targetField = if (reason == ValidationErrorReason.PASSWORD_CONFIRMATION_MISMATCH) {
                "password_confirmation"
            } else {
                normalizedField
            }
            result.putIfAbsent(targetField, reason)
        }
        return result
    }

    private fun extractActiveOrderCount(body: ApiErrorResponse?): Int {
        if (body == null) return 0
        val direct = body.activeOrdersCount ?: body.activeOrderCount ?: body.orderCount
        if (direct != null) return direct.coerceAtLeast(0)
        val obj = body.data as? JsonObject ?: return 0
        val nested = (obj["active_orders_count"] as? JsonPrimitive)?.intOrNull
            ?: (obj["active_order_count"] as? JsonPrimitive)?.intOrNull
            ?: (obj["order_count"] as? JsonPrimitive)?.intOrNull
            ?: (obj["count"] as? JsonPrimitive)?.intOrNull
        return (nested ?: 0).coerceAtLeast(0)
    }

    fun mapThrowable(throwable: Throwable): MappedApiError {
        return when (throwable) {
            is SocketTimeoutException -> MappedApiError.Timeout
            is UnknownServiceException -> MappedApiError.CleartextBlocked
            is ConnectException -> MappedApiError.ConnectionRefused
            is UnknownHostException -> MappedApiError.UnknownHost
            is IOException -> MappedApiError.NoConnection
            else -> MappedApiError.Unknown()
        }
    }
}
