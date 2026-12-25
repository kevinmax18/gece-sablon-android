package com.gecesablon.app.data.repository

import com.gecesablon.app.core.network.ApiCallOutcome
import com.gecesablon.app.core.network.MappedApiError
import com.gecesablon.app.core.network.safeApiCall
import com.gecesablon.app.core.network.safeApiCallDetailed
import com.gecesablon.app.core.network.safeApiCallUnit
import com.gecesablon.app.core.network.safeApiCallUnitDetailed
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.DeviceSession
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.remote.GeceRemoteApi
import com.gecesablon.app.data.remote.dto.ChangePasswordRequestDto
import com.gecesablon.app.data.remote.dto.DeleteAccountRequestDto
import com.gecesablon.app.data.remote.dto.ForgotPasswordRequestDto
import com.gecesablon.app.data.remote.dto.LoginRequestDto
import com.gecesablon.app.data.remote.dto.RegisterRequestDto
import com.gecesablon.app.data.remote.dto.ResendOtpRequestDto
import com.gecesablon.app.data.remote.dto.ResetPasswordRequestDto
import com.gecesablon.app.data.remote.dto.UpdateProfileRequestDto
import com.gecesablon.app.data.remote.dto.UserDto
import com.gecesablon.app.data.remote.dto.VerifyEmailRequestDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Implementasi riil AuthRepository yang terhubung ke REST API Laravel via GeceRemoteApi.
 * Role akun ditentukan sepenuhnya oleh server.
 * Repository ini tidak menyimpan sesi, email, OTP, atau kata sandi secara mandiri.
 */
class RemoteAuthRepository(
    private val api: GeceRemoteApi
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
        val request = LoginRequestDto(
            login = email,
            password = password,
            deviceName = deviceName?.trim()?.takeIf { it.isNotEmpty() }
        )

        return when (
            val outcome = safeApiCallDetailed(isPublicAuthEndpoint = true) { api.login(request) }
        ) {
            is ApiCallOutcome.Error -> {
                val mapped = outcome.mapped
                if (mapped is MappedApiError.EmailNotVerified) {
                    LoginResult.EmailNotVerified(
                        OtpChallenge(
                            emailMasked = mapped.emailMasked,
                            resendAfterSeconds = mapped.resendAfterSeconds
                        )
                    )
                } else {
                    LoginResult.Error(outcome.message)
                }
            }
            is ApiCallOutcome.Success -> {
                val data = outcome.data
                val role = try {
                    Role.valueOf(data.user.role.uppercase())
                } catch (_: IllegalArgumentException) {
                    return LoginResult.Error("Peran akun tidak dikenal.")
                }

                LoginResult.Success(
                    Session(
                        token = data.token,
                        role = role,
                        name = data.user.name,
                        userId = data.user.id.toString()
                    )
                )
            }
        }
    }

    override suspend fun register(
        name: String,
        phone: String,
        email: String,
        password: String
    ): Resource<OtpChallenge> {
        val request = RegisterRequestDto(
            name = name,
            phone = phone,
            email = email,
            password = password
        )

        return when (
            val outcome = safeApiCallDetailed(isPublicAuthEndpoint = true) { api.register(request) }
        ) {
            is ApiCallOutcome.Error -> Resource.Error(
                message = outcome.message,
                fieldErrors = outcome.fieldErrors,
                isOtpInvalid = outcome.mapped is MappedApiError.OtpInvalid,
                isOtpCancelled = outcome.mapped is MappedApiError.OtpTooManyAttempts
            )
            is ApiCallOutcome.Success -> {
                Resource.Success(
                    OtpChallenge(
                        emailMasked = outcome.data.emailMasked,
                        resendAfterSeconds = outcome.data.resendAfter.coerceAtLeast(0)
                    )
                )
            }
        }
    }

    override suspend fun getProfile(): Resource<UserProfile> {
        return mapUserProfileResponse(safeApiCall { api.getMe() })
    }

    override suspend fun updateProfile(name: String, phone: String): Resource<UserProfile> {
        val request = UpdateProfileRequestDto(name = name, phone = phone)
        return mapUserProfileResponse(safeApiCall { api.updateProfile(request) })
    }

    override suspend fun uploadAvatar(
        imageBytes: ByteArray,
        fileName: String,
        mimeType: String
    ): Resource<UserProfile> {
        val mediaType = mimeType.toMediaTypeOrNull() ?: "image/jpeg".toMediaTypeOrNull()
        val requestBody = imageBytes.toRequestBody(mediaType)
        val part = MultipartBody.Part.createFormData("image", fileName, requestBody)
        return mapUserProfileResponse(safeApiCall { api.uploadAvatar(part) })
    }

    override suspend fun deleteAvatar(): Resource<Unit> {
        val res = safeApiCallUnit { api.deleteAvatar() }
        if (res is Resource.Success) {
            _profile.value = _profile.value?.copy(avatarPath = null)
        }
        return res
    }

    private fun mapUserProfileResponse(result: Resource<UserDto>): Resource<UserProfile> {
        return when (result) {
            is Resource.Loading -> Resource.Loading
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Success -> {
                val dto = result.data
                val role = try {
                    Role.valueOf(dto.role.trim().uppercase())
                } catch (_: IllegalArgumentException) {
                    return Resource.Error("Peran akun tidak dikenal.")
                }
                val userProfile = UserProfile(
                    id = dto.id.toString(),
                    name = dto.name,
                    email = dto.email,
                    phone = dto.phone,
                    role = role,
                    avatarPath = dto.avatarPath
                )
                _profile.value = userProfile
                Resource.Success(userProfile)
            }
        }
    }

    override suspend fun verifyEmail(email: String, code: String): VerifyOtpResult {
        val request = VerifyEmailRequestDto(email = email, code = code)
        return when (
            val outcome = safeApiCallUnitDetailed(isPublicAuthEndpoint = true) { api.verifyEmail(request) }
        ) {
            is ApiCallOutcome.Success -> VerifyOtpResult.Success
            is ApiCallOutcome.Error -> {
                when (val mapped = outcome.mapped) {
                    is MappedApiError.OtpTooManyAttempts -> VerifyOtpResult.CodeCancelled(outcome.message)
                    is MappedApiError.RateLimited -> VerifyOtpResult.RateLimited(
                        retryAfterSeconds = mapped.retryAfterSeconds,
                        message = outcome.message
                    )
                    else -> VerifyOtpResult.Error(
                        message = outcome.message,
                        fieldErrors = outcome.fieldErrors,
                        isOtpInvalid = mapped is MappedApiError.OtpInvalid
                    )
                }
            }
        }
    }

    override suspend fun resendEmailVerification(email: String): ResendOtpResult {
        val request = ResendOtpRequestDto(email = email)
        return when (
            val outcome = safeApiCallDetailed(isPublicAuthEndpoint = true) {
                api.resendEmailVerification(request)
            }
        ) {
            is ApiCallOutcome.Success -> {
                ResendOtpResult.Success(
                    OtpChallenge(
                        emailMasked = outcome.data.emailMasked,
                        resendAfterSeconds = outcome.data.resendAfter.coerceAtLeast(0)
                    )
                )
            }
            is ApiCallOutcome.Error -> {
                val mapped = outcome.mapped
                if (mapped is MappedApiError.OtpResendTooSoon) {
                    ResendOtpResult.TooSoon(
                        retryAfterSeconds = mapped.retryAfterSeconds,
                        message = outcome.message
                    )
                } else {
                    ResendOtpResult.Error(outcome.message)
                }
            }
        }
    }

    override suspend fun forgotPassword(email: String): Resource<Int> {
        val request = ForgotPasswordRequestDto(email = email)
        return when (
            val outcome = safeApiCallDetailed(isPublicAuthEndpoint = true) {
                api.forgotPassword(request)
            }
        ) {
            is ApiCallOutcome.Success -> {
                Resource.Success(outcome.data.resendAfter.coerceAtLeast(0))
            }
            is ApiCallOutcome.Error -> Resource.Error(
                message = outcome.message,
                fieldErrors = outcome.fieldErrors,
                isOtpInvalid = outcome.mapped is MappedApiError.OtpInvalid,
                isOtpCancelled = outcome.mapped is MappedApiError.OtpTooManyAttempts
            )
        }
    }

    override suspend fun resetPassword(
        email: String,
        code: String,
        password: String,
        passwordConfirmation: String
    ): Resource<Unit> {
        val request = ResetPasswordRequestDto(
            email = email,
            code = code,
            password = password,
            passwordConfirmation = passwordConfirmation
        )
        return when (
            val outcome = safeApiCallUnitDetailed(isPublicAuthEndpoint = true) {
                api.resetPassword(request)
            }
        ) {
            is ApiCallOutcome.Success -> Resource.Success(Unit)
            is ApiCallOutcome.Error -> Resource.Error(
                message = outcome.message,
                fieldErrors = outcome.fieldErrors,
                isOtpInvalid = outcome.mapped is MappedApiError.OtpInvalid,
                isOtpCancelled = outcome.mapped is MappedApiError.OtpTooManyAttempts
            )
        }
    }

    override suspend fun logout() {
        try {
            safeApiCallUnit { api.logout() }
        } catch (_: Exception) {
            // Sengaja diabaikan agar proses pembersihan sesi lokal tetap berjalan tuntas
        }
    }

    override suspend fun getSessions(): Resource<List<DeviceSession>> {
        return when (val result = safeApiCall { api.getSessions() }) {
            is Resource.Loading -> Resource.Loading
            is Resource.Error -> Resource.Error(result.message, result.fieldErrors)
            is Resource.Success -> Resource.Success(
                result.data.map { dto ->
                    DeviceSession(
                        id = dto.idString,
                        deviceName = dto.deviceName.orEmpty(),
                        lastUsedAt = dto.lastUsedAt,
                        isCurrent = dto.isCurrent
                    )
                }
            )
        }
    }

    override suspend fun revokeSession(sessionId: String): Resource<Unit> {
        return safeApiCallUnit { api.revokeSession(sessionId) }
    }

    override suspend fun revokeOtherSessions(): Resource<Unit> {
        return safeApiCallUnit { api.revokeOtherSessions() }
    }

    override suspend fun deleteMyAccount(password: String): DeleteAccountResult {
        val request = DeleteAccountRequestDto(password = password)
        return when (val outcome = safeApiCallUnitDetailed { api.deleteMyAccount(request) }) {
            is ApiCallOutcome.Success -> DeleteAccountResult.Success
            is ApiCallOutcome.Error -> {
                when (val mapped = outcome.mapped) {
                    is MappedApiError.AccountHasActiveOrders -> {
                        DeleteAccountResult.ActiveOrders(
                            count = mapped.activeOrderCount,
                            message = outcome.message
                        )
                    }
                    is MappedApiError.ValidationFailed -> {
                        val pwdErr = outcome.fieldErrors["password"]
                            ?: outcome.fieldErrors["current_password"]
                            ?: outcome.message
                        DeleteAccountResult.PasswordError(pwdErr)
                    }
                    else -> DeleteAccountResult.Error(outcome.message)
                }
            }
        }
    }

    override suspend fun changePassword(
        actor: Session,
        oldPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Resource<Unit> {
        val request = ChangePasswordRequestDto(
            currentPassword = oldPassword,
            password = newPassword,
            passwordConfirmation = confirmPassword
        )
        return safeApiCallUnit {
            api.changePassword(request)
        }
    }
}
