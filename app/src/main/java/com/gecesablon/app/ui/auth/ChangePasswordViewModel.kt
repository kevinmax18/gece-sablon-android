package com.gecesablon.app.ui.auth

import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.GeceApp
import com.gecesablon.app.R
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.util.PasswordRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.repository.AuthRepository
import com.gecesablon.app.ui.components.toLocalizedString
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UiState untuk formulir Ubah Kata Sandi.
 */
data class ChangePasswordUiState(
    val oldPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val email: String? = null,
    val criteria: PasswordRules.CriteriaStatus = PasswordRules.CriteriaStatus(),
    val isLoading: Boolean = false,
    val oldPasswordError: String? = null,
    val newPasswordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null
)

/**
 * Event satu kali untuk UI (misal: pesan sukses & navigasi kembali).
 */
sealed interface ChangePasswordEvent {
    data class Success(val message: String) : ChangePasswordEvent
}

/**
 * ViewModel untuk menangani perubahan kata sandi.
 */
class ChangePasswordViewModel(
    private val authRepository: AuthRepository,
    private val sessionStore: SessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChangePasswordUiState())
    val uiState: StateFlow<ChangePasswordUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ChangePasswordEvent>()
    val events: SharedFlow<ChangePasswordEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val profileRes = authRepository.getProfile()
            if (profileRes is Resource.Success) {
                val email = profileRes.data.email
                _uiState.update { state ->
                    state.copy(
                        email = email,
                        criteria = PasswordRules.evaluateCriteria(
                            password = state.newPassword,
                            email = email,
                            oldPassword = state.oldPassword
                        )
                    )
                }
            }
        }
    }

    fun onOldPasswordChange(value: String) {
        _uiState.update { state ->
            state.copy(
                oldPassword = value,
                oldPasswordError = null,
                generalError = null,
                criteria = PasswordRules.evaluateCriteria(
                    password = state.newPassword,
                    email = state.email,
                    oldPassword = value
                )
            )
        }
    }

    fun onNewPasswordChange(value: String) {
        _uiState.update { state ->
            state.copy(
                newPassword = value,
                newPasswordError = null,
                generalError = null,
                criteria = PasswordRules.evaluateCriteria(
                    password = value,
                    email = state.email,
                    oldPassword = state.oldPassword
                )
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null, generalError = null) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        val ctx = ContextCompat.getContextForLanguage(GeceApp.instance)
        val oldError = if (state.oldPassword.isBlank()) ctx.getString(R.string.val_err_required) else null
        val newViolation = PasswordRules.findFirstViolation(
            password = state.newPassword,
            email = state.email,
            oldPassword = state.oldPassword
        )
        val newError = newViolation?.toLocalizedString(ctx)
        val confirmError = when {
            state.confirmPassword.isBlank() -> ctx.getString(R.string.val_err_required)
            state.confirmPassword != state.newPassword -> ctx.getString(R.string.val_err_password_confirm)
            else -> null
        }

        if (oldError != null || newError != null || confirmError != null) {
            _uiState.update {
                it.copy(
                    oldPasswordError = oldError,
                    newPasswordError = newError,
                    confirmPasswordError = confirmError
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, generalError = null) }

        viewModelScope.launch {
            val session = sessionStore.session.firstOrNull()
            if (session == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalError = ctx.getString(R.string.error_session_expired)
                    )
                }
                return@launch
            }

            when (
                val result = authRepository.changePassword(
                    actor = session,
                    oldPassword = state.oldPassword,
                    newPassword = state.newPassword,
                    confirmPassword = state.confirmPassword
                )
            ) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(ChangePasswordEvent.Success(ctx.getString(R.string.change_password_success)))
                }
                is Resource.Error -> {
                    val oldFieldErr = result.fieldErrors["current_password"]
                    val newFieldErr = result.fieldErrors["password"] ?: result.fieldErrors["new_password"]
                    val confirmFieldErr = result.fieldErrors["password_confirmation"]
                    val hasFieldErrors = oldFieldErr != null || newFieldErr != null || confirmFieldErr != null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            oldPasswordError = oldFieldErr,
                            newPasswordError = newFieldErr,
                            confirmPasswordError = confirmFieldErr,
                            generalError = if (hasFieldErrors) null else result.message
                        )
                    }
                }
                is Resource.Loading -> {
                    // no-op
                }
            }
        }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            sessionStore: SessionStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(ChangePasswordViewModel::class.java)) {
                    return ChangePasswordViewModel(authRepository, sessionStore) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
