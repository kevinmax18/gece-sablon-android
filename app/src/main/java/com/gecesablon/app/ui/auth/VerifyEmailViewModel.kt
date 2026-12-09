package com.gecesablon.app.ui.auth

import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.GeceApp
import com.gecesablon.app.R
import com.gecesablon.app.core.util.OtpAttemptRules
import com.gecesablon.app.core.util.OtpRules
import com.gecesablon.app.core.util.ResendCooldown
import com.gecesablon.app.data.repository.AuthRepository
import com.gecesablon.app.data.repository.ResendOtpResult
import com.gecesablon.app.data.repository.VerifyOtpResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VerifyEmailUiState(
    val emailMasked: String = "",
    val code: String = "",
    val codeError: String? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val remainingCooldownSeconds: Int = 0,
    val isCodeCancelled: Boolean = false,
    val isLoading: Boolean = false,
    val isResending: Boolean = false,
    val verifiedSuccess: Boolean = false
)

class VerifyEmailViewModel(
    private val authRepository: AuthRepository,
    private val authFlowHolder: AuthFlowHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        VerifyEmailUiState(
            emailMasked = authFlowHolder.emailMasked,
            remainingCooldownSeconds = ResendCooldown.remainingSeconds(
                nowMillis = System.currentTimeMillis(),
                resendAfterEpochMillis = authFlowHolder.resendAfterEpochMillis
            )
        )
    )
    val uiState: StateFlow<VerifyEmailUiState> = _uiState.asStateFlow()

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
        _uiState.update {
            it.copy(
                code = sanitized,
                codeError = null,
                errorMessage = null
            )
        }
    }

    fun verify(emptyError: String, digitsError: String) {
        val state = _uiState.value
        if (state.isLoading || state.isResending || state.isCodeCancelled) return

        val code = state.code
        val validationError = when {
            code.isBlank() -> emptyError
            !OtpRules.isValid(code) -> digitsError
            else -> null
        }
        if (validationError != null) {
            _uiState.update { it.copy(codeError = validationError) }
            return
        }

        val email = authFlowHolder.pendingEmail
        if (email.isBlank()) {
            _uiState.update { it.copy(codeError = null, errorMessage = digitsError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            when (val result = authRepository.verifyEmail(email = email, code = code)) {
                is VerifyOtpResult.Success -> {
                    authFlowHolder.setSuccessMessage(R.string.verify_email_success_msg)
                    authFlowHolder.clearSensitiveData()
                    _uiState.update { it.copy(isLoading = false, verifiedSuccess = true) }
                }
                is VerifyOtpResult.CodeCancelled -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            code = "",
                            codeError = null,
                            isCodeCancelled = true,
                            errorMessage = result.message
                        )
                    }
                }
                is VerifyOtpResult.RateLimited -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
                is VerifyOtpResult.Error -> {
                    if (result.isOtpInvalid) {
                        val outcome = OtpAttemptRules.onInvalidOtp(invalidOtpAttempts)
                        invalidOtpAttempts = outcome.nextCount
                        if (outcome.isCancelled) {
                            val cancelMsg = ContextCompat.getContextForLanguage(GeceApp.instance)
                                .getString(R.string.error_otp_too_many_attempts)
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    code = "",
                                    codeError = null,
                                    isCodeCancelled = true,
                                    errorMessage = cancelMsg
                                )
                            }
                            return@launch
                        }
                    }
                    val codeErr = result.fieldErrors["code"]
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            codeError = codeErr,
                            errorMessage = if (codeErr == null) result.message else null
                        )
                    }
                }
            }
        }
    }

    fun resendCode(resendSuccessText: String) {
        val state = _uiState.value
        if (state.isLoading || state.isResending) return

        val remaining = ResendCooldown.remainingSeconds(
            nowMillis = System.currentTimeMillis(),
            resendAfterEpochMillis = authFlowHolder.resendAfterEpochMillis
        )
        if (remaining > 0) return

        val email = authFlowHolder.pendingEmail
        if (email.isBlank()) return

        _uiState.update { it.copy(isResending = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            when (val result = authRepository.resendEmailVerification(email = email)) {
                is ResendOtpResult.Success -> {
                    invalidOtpAttempts = OtpAttemptRules.reset()
                    authFlowHolder.updateCooldown(
                        delaySeconds = result.challenge.resendAfterSeconds,
                        emailMasked = result.challenge.emailMasked
                    )
                    _uiState.update {
                        it.copy(
                            isResending = false,
                            isCodeCancelled = false,
                            codeError = null,
                            errorMessage = null,
                            emailMasked = authFlowHolder.emailMasked,
                            remainingCooldownSeconds = ResendCooldown.remainingSeconds(
                                System.currentTimeMillis(),
                                authFlowHolder.resendAfterEpochMillis
                            ),
                            infoMessage = resendSuccessText
                        )
                    }
                }
                is ResendOtpResult.TooSoon -> {
                    authFlowHolder.updateCooldown(delaySeconds = result.retryAfterSeconds)
                    _uiState.update {
                        it.copy(
                            isResending = false,
                            remainingCooldownSeconds = ResendCooldown.remainingSeconds(
                                System.currentTimeMillis(),
                                authFlowHolder.resendAfterEpochMillis
                            ),
                            errorMessage = result.message
                        )
                    }
                }
                is ResendOtpResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isResending = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onNavigated() {
        _uiState.update { it.copy(verifiedSuccess = false) }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            authFlowHolder: AuthFlowHolder
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return VerifyEmailViewModel(
                    authRepository = authRepository,
                    authFlowHolder = authFlowHolder
                ) as T
            }
        }
    }
}
