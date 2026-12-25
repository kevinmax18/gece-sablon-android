package com.gecesablon.app.data.repository

import com.gecesablon.app.core.util.AccountRules
import com.gecesablon.app.core.util.PasswordRules
import com.gecesablon.app.core.util.PhoneRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.local.AccountStore
import com.gecesablon.app.data.model.DeviceSession
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Implementasi palsu AuthRepository untuk autentikasi in-memory.
 * Menggunakan shared [AccountStore] bersama [FakeAccountRepository].
 * Meniru latensi jaringan ±800 ms.
 *
 * TODO: Hapus di Tahap 8 — ganti dengan implementasi yang memanggil API Laravel.
 * TODO: server yang menyimpan hash password
 * TODO: di API asli aktor dari token
 */
class FakeAuthRepository(
    private val accountStore: AccountStore = AccountStore()
) : AuthRepository {

    private val _profile = MutableStateFlow<UserProfile?>(null)
    override val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    override fun clearProfile() {
        _profile.value = null
    }

    override suspend fun login(
        email: String,
        password: String,
        deviceName: String?
    ): LoginResult {
        delay(800) // meniru latensi jaringan

        val account = accountStore.findByIdentifier(email)
            ?: return LoginResult.Error("Email atau kata sandi salah.")

        // Periksa status keaktifan akun
        if (!account.isActive) {
            return LoginResult.Error("Akun dinonaktifkan. Hubungi Owner.")
        }

        if (!accountStore.verifyPassword(account, password)) {
            return LoginResult.Error("Email atau kata sandi salah.")
        }

        return LoginResult.Success(
            Session(
                token = UUID.randomUUID().toString(),
                role = account.role,
                name = account.name,
                userId = account.id
            )
        )
    }

    override suspend fun register(
        name: String,
        phone: String,
        email: String,
        password: String
    ): Resource<OtpChallenge> {
        delay(800) // meniru latensi jaringan

        val allEmails = accountStore.getAllAccounts().map { it.email }
        AccountRules.validasiKeunikanEmail(email, allEmails)?.let {
            return Resource.Error("Email sudah digunakan oleh akun lain.")
        }

        // Validasi format nomor HP
        PhoneRules.validate(phone)?.let {
            return Resource.Error(it)
        }

        // Tolak duplikat nomor HP terhadap SEMUA akun setelah dinormalisasi
        val allPhones = accountStore.getAllAccounts().map { it.phone }
        PhoneRules.validateUniqueness(phone, allPhones)?.let {
            return Resource.Error(it)
        }

        // Tambahkan akun baru — role SELALU CUSTOMER, tidak menerima role dari UI
        // TODO: server yang menyimpan hash password
        accountStore.addCustomerAccount(
            name = name,
            email = email,
            phone = phone,
            password = password
        )

        return Resource.Success(
            OtpChallenge(
                emailMasked = email,
                resendAfterSeconds = 60
            )
        )
    }

    override suspend fun getProfile(): Resource<UserProfile> {
        val first = accountStore.getAllAccounts().firstOrNull()
            ?: return Resource.Error("Profil tidak ditemukan.")
        return Resource.Success(
            UserProfile(
                id = first.id,
                name = first.name,
                email = first.email,
                phone = first.phone,
                role = first.role
            )
        )
    }

    override suspend fun updateProfile(name: String, phone: String): Resource<UserProfile> {
        val first = accountStore.getAllAccounts().firstOrNull()
            ?: return Resource.Error("Profil tidak ditemukan.")
        return Resource.Success(
            UserProfile(
                id = first.id,
                name = name,
                email = first.email,
                phone = phone,
                role = first.role
            )
        )
    }

    override suspend fun uploadAvatar(
        imageBytes: ByteArray,
        fileName: String,
        mimeType: String
    ): Resource<UserProfile> {
        return getProfile()
    }

    override suspend fun deleteAvatar(): Resource<Unit> {
        return Resource.Success(Unit)
    }

    override suspend fun verifyEmail(email: String, code: String): VerifyOtpResult {
        delay(500)
        return VerifyOtpResult.Success
    }

    override suspend fun resendEmailVerification(email: String): ResendOtpResult {
        delay(500)
        return ResendOtpResult.Success(OtpChallenge(emailMasked = email, resendAfterSeconds = 60))
    }

    override suspend fun forgotPassword(email: String): Resource<Int> {
        delay(500)
        return Resource.Success(60)
    }

    override suspend fun resetPassword(
        email: String,
        code: String,
        password: String,
        passwordConfirmation: String
    ): Resource<Unit> {
        delay(500)
        return Resource.Success(Unit)
    }

    override suspend fun logout() {
        // Fake: tidak ada token di server yang perlu dibatalkan.
        // Tahap 8: panggil API untuk invalidate token.
    }

    override suspend fun getSessions(): Resource<List<DeviceSession>> {
        // TODO: ganti ke Retrofit setelah endpoint siap (sudah memakai RemoteAuthRepository)
        return Resource.Success(emptyList())
    }

    override suspend fun revokeSession(sessionId: String): Resource<Unit> {
        // TODO: ganti ke Retrofit setelah endpoint siap (sudah memakai RemoteAuthRepository)
        return Resource.Success(Unit)
    }

    override suspend fun revokeOtherSessions(): Resource<Unit> {
        // TODO: ganti ke Retrofit setelah endpoint siap (sudah memakai RemoteAuthRepository)
        return Resource.Success(Unit)
    }

    override suspend fun deleteMyAccount(password: String): DeleteAccountResult {
        // TODO: ganti ke Retrofit setelah endpoint siap (sudah memakai RemoteAuthRepository)
        return DeleteAccountResult.Success
    }

    override suspend fun changePassword(
        actor: Session,
        oldPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Resource<Unit> {
        delay(600) // meniru latensi jaringan

        val account = accountStore.findById(actor.userId)
            ?: accountStore.getAllAccounts().find { it.name.equals(actor.name, ignoreCase = true) }
            ?: return Resource.Error("Akun tidak ditemukan atau sesi tidak valid.")

        if (!account.isActive) {
            return Resource.Error("Akun dinonaktifkan. Hubungi Owner.")
        }

        if (!accountStore.verifyPassword(account, oldPassword)) {
            return Resource.Error("Kata sandi lama salah.")
        }

        val validation = PasswordRules.validasiBaru(oldPassword, newPassword, confirmPassword)
        if (!validation.isValid) {
            val errorMsg = validation.newPasswordError
                ?: validation.oldPasswordError
                ?: "Format kata sandi baru tidak memenuhi syarat."
            return Resource.Error(errorMsg)
        }

        // TODO: server yang menyimpan hash password
        // TODO: di API asli aktor dari token
        accountStore.updatePassword(account.id, newPassword)
        return Resource.Success(Unit)
    }
}
