package com.gecesablon.app.ui.auth

import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.GeceApp
import com.gecesablon.app.R
import com.gecesablon.app.core.util.OtpAttemptRules
import com.gecesablon.app.core.util.OtpRules
import com.gecesablon.app.core.util.PasswordRules
import com.gecesablon.app.core.util.ResendCooldown
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.repository.AuthRepository
import com.gecesablon.app.ui.components.toLocalizedString
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResetPasswordUiState(
    val code: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordCriteria: PasswordRules.CriteriaStatus = PasswordRules.CriteriaStatus(),
    val showNotSameAsEmail: Boolean = false,
    val codeError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val remainingCooldownSeconds: Int = 0,
    val isCodeCancelled: Boolean = false,
    val isLoading: Boolean = false,
    val isResending: Boolean = false,
    val resetSuccess: Boolean = false
)

class ResetPasswordViewModel(
    private val authRepository: AuthRepository,
    private val authFlowHolder: AuthFlowHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ResetPasswordUiState(
            showNotSameAsEmail = authFlowHolder.pendingEmail.isNotBlank(),
            remainingCooldownSeconds = ResendCooldown.remainingSeconds(
                nowMillis = System.currentTimeMillis(),
                resendAfterEpochMillis = authFlowHolder.resendAfterEpochMillis
            )
        )
    )
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    private var invalidOtpAttempts: Int = 0

    init {
        startCooldownTicker()
    }

    private fun startCooldownTicker() {
        viewModelScope.launch {
            while (true) {
                val remaining = ResendCooldown.remainingSeconds(
                    nowMillis = System.currentTimeMillis(),
                    resendAfterEpochMillis = authFlowHolder.resendAfterEpochMillis
                )
                _uiState.update { it.copy(remainingCooldownSeconds = remaining) }
                if (remaining > 0) {
                    delay(1000L)
                } else {
                    delay(500L)
                }
            }
        }
    }

    fun onCodeChange(raw: String) {
        val sanitized = OtpRules.sanitize(raw)
        _uiState.update { it.copy(code = sanitized, codeError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                errorMessage = null,
                passwordCriteria = PasswordRules.evaluateCriteria(
                    password = value,
                    email = authFlowHolder.pendingEmail
                )
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, errorMessage = null)
        }
    }

    fun submit(
        otpEmptyError: String,
        otpDigitsError: String,
        passwordMinError: String,
        passwordAlphaNumError: String,
        confirmError: String
    ) {
        val state = _uiState.value
        if (state.isLoading || state.isResending || state.isCodeCancelled) return

        val codeErr = when {
            state.code.isBlank() -> otpEmptyError
            !OtpRules.isValid(state.code) -> otpDigitsError
            else -> null
        }

        val ctx = ContextCompat.getContextForLanguage(GeceApp.instance)
        val passErr = PasswordRules.findFirstViolation(
            password = state.password,
            email = authFlowHolder.pendingEmail
        )?.toLocalizedString(ctx)

        val confErr = if (state.confirmPassword != state.password) confirmError else null

        if (codeErr != null || passErr != null || confErr != null) {
            _uiState.update {
                it.copy(
                    codeError = codeErr,
                    passwordError = passErr,
                    confirmPasswordError = confErr
                )
            }
            return
        }

        val email = authFlowHolder.pendingEmail
        if (email.isBlank()) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            when (
                val result = authRepository.resetPassword(
                    email = email,
                    code = state.code,
                    password = state.password,
                    passwordConfirmation = state.confirmPassword
                )
            ) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    authFlowHolder.setSuccessMessage(R.string.reset_password_success_msg)
                    authFlowHolder.clearSensitiveData()
                    _uiState.update { it.copy(isLoading = false, resetSuccess = true) }
                }
                is Resource.Error -> {
                    if (result.isOtpCancelled) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                code = "",
                                codeError = null,
                                isCodeCancelled = true,
                                errorMessage = result.message
                            )
                        }
                        return@launch
                    }
                    if (result.isOtpInvalid) {
                        val outcome = OtpAttemptRules.onInvalidOtp(invalidOtpAttempts)
                        invalidOtpAttempts = outcome.nextCount
                        if (outcome.isCancelled) {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    code = "",
                                    codeError = null,
                                    isCodeCancelled = true,
                                    errorMessage = ctx.getString(R.string.error_otp_too_many_attempts)
                                )
                            }
                            return@launch
                        }
                    }
                    val fCode = result.fieldErrors["code"]
                    val fPass = result.fieldErrors["password"]
                    val fConfirm = result.fieldErrors["password_confirmation"]
                    val hasFieldErr = fCode != null || fPass != null || fConfirm != null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            codeError = fCode,
                            passwordError = fPass,
                            confirmPasswordError = fConfirm,
                            errorMessage = if (hasFieldErr) null else result.message
                        )
                    }
                }
            }
        }
    }

    fun resendCode(genericSentMessage: String) {
        val state = _uiState.value
        if (state.isLoading || state.isResending || state.isCodeCancelled) return

        val remaining = ResendCooldown.remainingSeconds(
            nowMillis = System.currentTimeMillis(),
            resendAfterEpochMillis = authFlowHolder.resendAfterEpochMillis
        )
        if (remaining > 0) return

        val email = authFlowHolder.pendingEmail
        if (email.isBlank()) return

        _uiState.update { it.copy(isResending = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            when (val result = authRepository.forgotPassword(email)) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    invalidOtpAttempts = OtpAttemptRules.reset()
                    val cooldown = result.data.coerceAtLeast(ResendCooldown.DEFAULT_COOLDOWN_SECONDS)
                    authFlowHolder.updateCooldown(delaySeconds = cooldown)
                    _uiState.update {
                        it.copy(
                            isResending = false,
                            isCodeCancelled = false,
                            errorMessage = null,
                            remainingCooldownSeconds = ResendCooldown.remainingSeconds(
                                System.currentTimeMillis(),
                                authFlowHolder.resendAfterEpochMillis
                            ),
                            infoMessage = genericSentMessage
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isResending = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onNavigated() {
        _uiState.update { it.copy(resetSuccess = false) }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            authFlowHolder: AuthFlowHolder
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ResetPasswordViewModel(
                    authRepository = authRepository,
                    authFlowHolder = authFlowHolder
                ) as T
            }
        }
    }
}
