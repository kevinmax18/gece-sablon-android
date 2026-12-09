package com.gecesablon.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.util.EmailRules
import com.gecesablon.app.core.util.ResendCooldown
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val navigateToReset: Boolean = false
)

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository,
    private val authFlowHolder: AuthFlowHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun submit(emptyError: String, invalidError: String) {
        val state = _uiState.value
        if (state.isLoading) return

        val trimmed = state.email.trim()
        val emailError = when {
            trimmed.isBlank() -> emptyError
            !EmailRules.isValidFormat(trimmed) -> invalidError
            else -> null
        }
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = authRepository.forgotPassword(trimmed)) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    val cooldown = result.data.coerceAtLeast(ResendCooldown.DEFAULT_COOLDOWN_SECONDS)
                    authFlowHolder.startPasswordReset(
                        email = trimmed,
                        resendAfterSeconds = cooldown
                    )
                    _uiState.update { it.copy(isLoading = false, navigateToReset = true) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun onNavigated() {
        _uiState.update { it.copy(navigateToReset = false) }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            authFlowHolder: AuthFlowHolder
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ForgotPasswordViewModel(
                    authRepository = authRepository,
                    authFlowHolder = authFlowHolder
                ) as T
            }
        }
    }
}
