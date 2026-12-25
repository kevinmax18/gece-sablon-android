package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request DTO untuk login ke API Laravel.
 * Field diberi nama "login" (sesuai validasi di AuthController Laravel).
 */
@Serializable
data class LoginRequestDto(
    @SerialName("login") val login: String,
    @SerialName("password") val password: String,
    @SerialName("device_name") val deviceName: String? = null
)

/**
 * Request DTO untuk registrasi akun pelanggan baru di API Laravel.
 */
@Serializable
data class RegisterRequestDto(
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("phone") val phone: String,
    @SerialName("password") val password: String
)

/**
 * DTO data user yang dikembalikan oleh backend Laravel.
 */
@Serializable
data class UserDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("email") val email: String? = null,
    @SerialName("phone") val phone: String? = null,
    @SerialName("role") val role: String,
    @SerialName("is_active") val isActive: Boolean? = true,
    @SerialName("avatar_path") val avatarPath: String? = null
)

@Serializable
data class UpdateProfileRequestDto(
    @SerialName("name") val name: String,
    @SerialName("phone") val phone: String
)

/**
 * DTO muatan data respons login (token + user).
 */
@Serializable
data class AuthResponseDataDto(
    @SerialName("token") val token: String,
    @SerialName("user") val user: UserDto
)

/**
 * DTO tantangan verifikasi OTP (dikembalikan oleh register 201, login 403 EMAIL_NOT_VERIFIED,
 * dan resend 200).
 */
@Serializable
data class OtpChallengeDataDto(
    @SerialName("email_masked") val emailMasked: String = "",
    @SerialName("resend_after") val resendAfter: Int = 0
)

/**
 * Request DTO untuk verifikasi email dengan kode OTP 6 digit.
 */
@Serializable
data class VerifyEmailRequestDto(
    @SerialName("email") val email: String,
    @SerialName("code") val code: String
)

/**
 * Request DTO untuk kirim ulang kode OTP verifikasi email.
 */
@Serializable
data class ResendOtpRequestDto(
    @SerialName("email") val email: String
)

/**
 * Request DTO untuk permintaan lupa kata sandi.
 */
@Serializable
data class ForgotPasswordRequestDto(
    @SerialName("email") val email: String
)

/**
 * Respons data opsional untuk lupa kata sandi (resend_after dalam detik).
 */
@Serializable
data class ForgotPasswordResponseDataDto(
    @SerialName("resend_after") val resendAfter: Int = 60
)

/**
 * Request DTO untuk atur ulang kata sandi dengan kode OTP.
 */
@Serializable
data class ResetPasswordRequestDto(
    @SerialName("email") val email: String,
    @SerialName("code") val code: String,
    @SerialName("password") val password: String,
    @SerialName("password_confirmation") val passwordConfirmation: String
)

/**
 * Request ubah kata sandi pengguna yang sedang login.
 */
@Serializable
data class ChangePasswordRequestDto(
    @SerialName("current_password") val currentPassword: String,
    @SerialName("password") val password: String,
    @SerialName("password_confirmation") val passwordConfirmation: String
)

/**
 * DTO stub autentikasi bawaan proyek.
 */
@Serializable
data class AuthDto(
    @SerialName("token") val token: String? = null
)
