package com.gecesablon.app.core.util

/**
 * Representasi terstruktur untuk kode error autentikasi & OTP Tahap 10.
 */
enum class AuthOtpErrorCode {
    EMAIL_NOT_VERIFIED,
    OTP_INVALID,
    OTP_EXPIRED,
    OTP_TOO_MANY_ATTEMPTS,
    OTP_RESEND_TOO_SOON,
    EMAIL_SEND_FAILED,
    RATE_LIMITED
}

/**
 * Pemetaan murni kode error server Tahap 10 (tanpa dependensi Android)
 * untuk verifikasi email OTP dan lupa/atur ulang kata sandi.
 */
object AuthErrorRules {

    const val CODE_EMAIL_NOT_VERIFIED = "EMAIL_NOT_VERIFIED"
    const val CODE_OTP_INVALID = "OTP_INVALID"
    const val CODE_OTP_EXPIRED = "OTP_EXPIRED"
    const val CODE_OTP_TOO_MANY_ATTEMPTS = "OTP_TOO_MANY_ATTEMPTS"
    const val CODE_OTP_RESEND_TOO_SOON = "OTP_RESEND_TOO_SOON"
    const val CODE_EMAIL_SEND_FAILED = "EMAIL_SEND_FAILED"

    /**
     * Memetakan status HTTP dan kode error bisnis dari server ke [AuthOtpErrorCode],
     * atau mengembalikan null jika bukan kode error khusus Tahap 10.
     */
    fun mapServerError(httpCode: Int, serverCode: String?): AuthOtpErrorCode? {
        return when (serverCode?.trim()?.uppercase()) {
            CODE_EMAIL_NOT_VERIFIED -> AuthOtpErrorCode.EMAIL_NOT_VERIFIED
            CODE_OTP_INVALID -> AuthOtpErrorCode.OTP_INVALID
            CODE_OTP_EXPIRED -> AuthOtpErrorCode.OTP_EXPIRED
            CODE_OTP_TOO_MANY_ATTEMPTS -> AuthOtpErrorCode.OTP_TOO_MANY_ATTEMPTS
            CODE_OTP_RESEND_TOO_SOON -> AuthOtpErrorCode.OTP_RESEND_TOO_SOON
            CODE_EMAIL_SEND_FAILED -> AuthOtpErrorCode.EMAIL_SEND_FAILED
            else -> if (httpCode == 429) AuthOtpErrorCode.RATE_LIMITED else null
        }
    }
}
