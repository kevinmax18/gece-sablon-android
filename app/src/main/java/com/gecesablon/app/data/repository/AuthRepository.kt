package com.gecesablon.app.data.repository

import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.DeviceSession
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import kotlinx.coroutines.flow.StateFlow

/**
 * Data profil akun yang diambil dari GET /api/me (hanya disimpan di memori state layar).
 */
data class UserProfile(
    val id: String,
    val name: String,
    val email: String?,
    val phone: String?,
    val role: Role,
    val avatarPath: String? = null
)

/**
 * Informasi tantangan verifikasi OTP yang dikembalikan server (tanpa data sensitif).
 */
data class OtpChallenge(
    val emailMasked: String,
    val resendAfterSeconds: Int
)

/**
 * Hasil operasi login.
 */
sealed class LoginResult {
    data class Success(val session: Session) : LoginResult()
    data class EmailNotVerified(val challenge: OtpChallenge) : LoginResult()
    data class Error(val message: String) : LoginResult()
}

/**
 * Hasil verifikasi OTP email. Membedakan kode yang sudah dibatalkan server (429 OTP_TOO_MANY_ATTEMPTS)
 * dan pembatasan laju umum (429 RATE_LIMITED).
 */
sealed class VerifyOtpResult {
    data object Success : VerifyOtpResult()
    data class CodeCancelled(val message: String) : VerifyOtpResult()
    data class RateLimited(val retryAfterSeconds: Int?, val message: String) : VerifyOtpResult()
    data class Error(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap(),
        val isOtpInvalid: Boolean = false
    ) : VerifyOtpResult()
}

/**
 * Hasil operasi kirim ulang OTP.
 */
sealed class ResendOtpResult {
    data class Success(val challenge: OtpChallenge) : ResendOtpResult()
    data class TooSoon(val retryAfterSeconds: Int, val message: String) : ResendOtpResult()
    data class Error(val message: String) : ResendOtpResult()
}

/**
 * Hasil operasi penghapusan akun pelanggan sendiri (DELETE /api/me).
 */
sealed class DeleteAccountResult {
    data object Success : DeleteAccountResult()
    data class ActiveOrders(val count: Int, val message: String) : DeleteAccountResult()
    data class PasswordError(val message: String) : DeleteAccountResult()
    data class Error(val message: String) : DeleteAccountResult()
}

/**
 * Kontrak repository autentikasi.
 * Role SELALU ditentukan oleh server/repository, tidak pernah diterima dari UI.
 */
interface AuthRepository {
    /**
     * Sumber data profil pengguna aktif di memori (null saat logout / 401 / tamu).
     */
    val profile: StateFlow<UserProfile?>

    /**
     * Mengosongkan cache profil di memori (saat logout atau 401).
     */
    fun clearProfile()
    /**
     * Login dengan email beserta kata sandi dan nama perangkat opsional.
     */
    suspend fun login(
        email: String,
        password: String,
        deviceName: String? = null
    ): LoginResult

    /**
     * Daftarkan akun pelanggan baru. Role selalu CUSTOMER.
     * Tidak mengembalikan token; pengguna harus memverifikasi email dengan OTP terlebih dahulu.
     */
    suspend fun register(
        name: String,
        phone: String,
        email: String,
        password: String
    ): Resource<OtpChallenge>

    /**
     * Mengambil profil pengguna yang sedang login dari server (GET /api/me).
     */
    suspend fun getProfile(): Resource<UserProfile>

    /**
     * Memperbarui nama dan no HP pengguna yang sedang login (PUT /api/profile).
     */
    suspend fun updateProfile(name: String, phone: String): Resource<UserProfile>

    /**
     * Mengunggah foto profil pengguna (POST /api/profile/avatar).
     */
    suspend fun uploadAvatar(
        imageBytes: ByteArray,
        fileName: String,
        mimeType: String
    ): Resource<UserProfile>

    /**
     * Menghapus foto profil pengguna (DELETE /api/profile/avatar).
     */
    suspend fun deleteAvatar(): Resource<Unit>

    /**
     * Verifikasi alamat email dengan kode OTP 6 digit.
     */
    suspend fun verifyEmail(email: String, code: String): VerifyOtpResult

    /**
     * Kirim ulang kode OTP verifikasi email.
     */
    suspend fun resendEmailVerification(email: String): ResendOtpResult

    /**
     * Mengirim permintaan lupa kata sandi (selalu sukses generik dari server).
     * Mengembalikan nilai resend_after (detik).
     */
    suspend fun forgotPassword(email: String): Resource<Int>

    /**
     * Mengatur ulang kata sandi menggunakan kode OTP 6 digit.
     */
    suspend fun resetPassword(
        email: String,
        code: String,
        password: String,
        passwordConfirmation: String
    ): Resource<Unit>

    /** Logout: membatalkan token sesi di server. */
    suspend fun logout()

    /**
     * Mengambil daftar sesi/perangkat aktif yang sedang masuk (GET /api/sessions).
     */
    suspend fun getSessions(): Resource<List<DeviceSession>>

    /**
     * Mencabut satu sesi/perangkat berdasarkan ID (DELETE /api/sessions/{id}).
     */
    suspend fun revokeSession(sessionId: String): Resource<Unit>

    /**
     * Keluar dari seluruh perangkat lain selain perangkat saat ini (DELETE /api/sessions).
     */
    suspend fun revokeOtherSessions(): Resource<Unit>

    /**
     * Menghapus akun pelanggan sendiri (DELETE /api/me).
     */
    suspend fun deleteMyAccount(password: String): DeleteAccountResult

    /**
     * Mengubah kata sandi akun pengguna yang sedang login.
     */
    suspend fun changePassword(
        actor: Session,
        oldPassword: String,
        newPassword: String,
        confirmPassword: String = newPassword
    ): Resource<Unit>
}
