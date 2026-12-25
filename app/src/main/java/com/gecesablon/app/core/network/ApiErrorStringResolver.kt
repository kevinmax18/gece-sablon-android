package com.gecesablon.app.core.network

import android.content.Context
import androidx.core.content.ContextCompat
import com.gecesablon.app.GeceApp
import com.gecesablon.app.R
import com.gecesablon.app.core.util.ImageValidationError

/**
 * Mengubah [MappedApiError] dan [ImageValidationError] menjadi teks terlokalisasi
 * dari strings.xml / values-en/strings.xml tanpa menampilkan pesan mentah server.
 */
object ApiErrorStringResolver {

    private fun localizedContext(): Context {
        return ContextCompat.getContextForLanguage(GeceApp.instance)
    }

    fun resolve(error: MappedApiError, context: Context = localizedContext()): String {
        return when (error) {
            is MappedApiError.SessionExpired -> context.getString(R.string.error_session_expired)
            is MappedApiError.InvalidCredentials -> context.getString(R.string.error_invalid_credentials)
            is MappedApiError.EmailNotVerified -> context.getString(R.string.error_email_not_verified)
            is MappedApiError.OtpInvalid -> context.getString(R.string.error_otp_invalid)
            is MappedApiError.OtpExpired -> context.getString(R.string.error_otp_expired)
            is MappedApiError.OtpTooManyAttempts -> context.getString(R.string.error_otp_too_many_attempts)
            is MappedApiError.OtpResendTooSoon -> context.getString(R.string.error_otp_resend_too_soon, error.retryAfterSeconds)
            is MappedApiError.EmailSendFailed -> context.getString(R.string.error_email_send_failed)
            is MappedApiError.RateLimited -> {
                val seconds = error.retryAfterSeconds
                if (seconds != null && seconds > 0) {
                    context.getString(R.string.error_rate_limited_retry, seconds)
                } else {
                    context.getString(R.string.error_rate_limited)
                }
            }
            is MappedApiError.WeakPassword -> context.getString(R.string.error_weak_password)
            is MappedApiError.Forbidden -> context.getString(R.string.error_forbidden)
            is MappedApiError.NotFound -> context.getString(R.string.error_not_found)
            is MappedApiError.CategoryInUse -> context.getString(R.string.error_category_in_use, error.productCount)
            is MappedApiError.CategoryColorInUse -> context.getString(R.string.error_category_color_in_use, error.productCount)
            is MappedApiError.CategorySizeInUse -> context.getString(R.string.error_category_size_in_use, error.productCount)
            is MappedApiError.AccountHasActiveOrders -> {
                if (error.activeOrderCount > 0) {
                    context.getString(R.string.error_account_has_active_orders_count, error.activeOrderCount)
                } else {
                    context.getString(R.string.error_account_has_active_orders)
                }
            }
            is MappedApiError.LastActivePrintSize -> context.getString(R.string.error_last_active_print_size)
            is MappedApiError.MaxActiveSlidesReached -> context.getString(R.string.error_max_active_slides)
            is MappedApiError.InvalidOrLargeImage -> context.getString(R.string.error_image_invalid_or_large)
            is MappedApiError.ValidationFailed -> {
                val fieldErrors = resolveFieldErrors(error, context)
                if (fieldErrors.isNotEmpty()) {
                    fieldErrors.values.distinct().joinToString(" ")
                } else {
                    val localizedFields = error.fields
                        .mapNotNull { resolveFieldName(it, context) }
                        .distinct()
                    if (localizedFields.isEmpty()) {
                        context.getString(R.string.error_validation_generic)
                    } else {
                        context.getString(R.string.error_validation_fields, localizedFields.joinToString(", "))
                    }
                }
            }
            is MappedApiError.ServerError -> context.getString(R.string.error_server)
            is MappedApiError.Timeout -> context.getString(R.string.error_timeout)
            is MappedApiError.NoConnection -> context.getString(R.string.error_no_connection)
            is MappedApiError.ConnectionRefused -> context.getString(R.string.error_connection_refused)
            is MappedApiError.UnknownHost -> context.getString(R.string.error_unknown_host)
            is MappedApiError.CleartextBlocked -> context.getString(R.string.error_cleartext_blocked)
            is MappedApiError.Unknown -> context.getString(R.string.error_unknown)
        }
    }

    fun resolveFieldErrors(
        error: MappedApiError,
        context: Context = localizedContext()
    ): Map<String, String> {
        if (error !is MappedApiError.ValidationFailed || error.errorCodes.isEmpty()) {
            return emptyMap()
        }
        return ApiErrorMapper.mapValidationErrorCodes(error.errorCodes)
            .mapValues { (_, reason) -> resolveValidationReason(reason, context) }
    }

    fun resolveValidationReason(
        reason: ValidationErrorReason,
        context: Context = localizedContext()
    ): String {
        val resId = when (reason) {
            ValidationErrorReason.EMAIL_UNIQUE -> R.string.val_err_email_unique
            ValidationErrorReason.PHONE_UNIQUE -> R.string.val_err_phone_unique
            ValidationErrorReason.PHONE_RESERVED -> R.string.val_err_phone_reserved
            ValidationErrorReason.PHONE_IN_USE_BY_ACCOUNT -> R.string.val_err_phone_in_use_by_account
            ValidationErrorReason.INVALID_PHONE -> R.string.val_err_phone_invalid
            ValidationErrorReason.INVALID_EMAIL -> R.string.val_err_email_invalid
            ValidationErrorReason.REQUIRED -> R.string.val_err_required
            ValidationErrorReason.STRONG_PASSWORD -> R.string.error_weak_password
            ValidationErrorReason.CURRENT_PASSWORD_INCORRECT -> R.string.val_err_current_password
            ValidationErrorReason.PASSWORD_SAME_AS_CURRENT -> R.string.val_err_password_same_as_old
            ValidationErrorReason.PASSWORD_SAME_AS_EMAIL -> R.string.val_err_password_same_as_email
            ValidationErrorReason.PASSWORD_CONFIRMATION_MISMATCH -> R.string.val_err_password_confirm
        }
        return context.getString(resId)
    }

    fun resolveImageValidation(error: ImageValidationError, context: Context = localizedContext()): String {
        return when (error) {
            ImageValidationError.INVALID_TYPE -> context.getString(R.string.error_image_invalid_type)
            ImageValidationError.FILE_TOO_LARGE -> context.getString(R.string.error_image_too_large)
            ImageValidationError.EMPTY_FILE -> context.getString(R.string.error_image_read_failed)
        }
    }

    private fun resolveFieldName(field: String, context: Context): String? {
        val resId = when (field.trim().lowercase()) {
            "nama" -> R.string.field_nama
            "name" -> R.string.field_nama
            "category_id", "category" -> R.string.field_category
            "image" -> R.string.field_image
            "nama_workshop" -> R.string.field_nama_workshop
            "no_whatsapp" -> R.string.field_no_whatsapp
            "alamat" -> R.string.field_alamat
            "jam_operasional" -> R.string.field_jam_operasional
            "email" -> R.string.field_email
            "phone", "no_hp" -> R.string.field_phone
            "password", "new_password" -> R.string.field_password
            "current_password" -> R.string.field_current_password
            "password_confirmation" -> R.string.field_password_confirmation
            "code" -> R.string.field_otp_code
            "tautan_peta" -> R.string.field_tautan_peta
            "instagram" -> R.string.field_instagram
            "judul" -> R.string.field_judul
            "aktif" -> R.string.field_aktif
            "slide_ids" -> R.string.field_slide_ids
            "base_price" -> R.string.field_base_price
            "description" -> R.string.field_description
            "material", "materials" -> R.string.field_material
            "colors", "color_ids" -> R.string.field_colors
            "sizes", "size_id" -> R.string.field_sizes
            "print_size_id" -> R.string.field_print_size
            "catatan_ukuran" -> R.string.field_catatan_ukuran
            "hex" -> R.string.field_hex
            "label" -> R.string.field_size_label
            "lebar_badan" -> R.string.field_lebar_badan
            "panjang_badan" -> R.string.field_panjang_badan
            "lengan_pendek" -> R.string.field_lengan_pendek
            "lengan_panjang" -> R.string.field_lengan_panjang
            "lebar_bawah" -> R.string.field_lebar_bawah
            else -> null
        }
        return resId?.let { context.getString(it) }
    }
}
