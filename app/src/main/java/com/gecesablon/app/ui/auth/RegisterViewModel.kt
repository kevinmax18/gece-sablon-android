package com.gecesablon.app.ui.auth

import androidx.core.content.ContextCompat
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.gecesablon.app.GeceApp
import com.gecesablon.app.R
import com.gecesablon.app.core.util.EmailRules
import com.gecesablon.app.core.util.PasswordRules
import com.gecesablon.app.core.util.PhoneRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.repository.AuthRepository
import com.gecesablon.app.ui.components.toLocalizedString
import com.gecesablon.app.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UiState untuk layar Register.
 * Error per-field ditampilkan di bawah masing-masing field saat Submit.
 */
data class RegisterUiState(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordCriteria: PasswordRules.CriteriaStatus = PasswordRules.CriteriaStatus(),
    val agreedToTerms: Boolean = false,
    val isLoading: Boolean = false,

    // Error per-field (null = tidak ada error)
    val nameError: String? = null,
    val phoneError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val termsError: String? = null,

    val globalError: String? = null,
    val needsVerification: Boolean = false,
    val redirect: String? = null,
    val productId: String? = null
)

/**
 * ViewModel untuk RegisterScreen.
 * Validasi dilakukan di sini; role tidak diterima dari UI (selalu CUSTOMER).
 */
class RegisterViewModel(
    private val authRepository: AuthRepository,
    private val authFlowHolder: AuthFlowHolder,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    init {
        val raw = savedStateHandle.get<String>("redirect")
        val safeRedirect = if (raw != null && raw in Routes.VALID_REDIRECTS) raw else null
        val rawProductId = savedStateHandle.get<String>("productId")
        _uiState.update { it.copy(redirect = safeRedirect, productId = rawProductId) }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null, globalError = null) }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value, phoneError = null, globalError = null) }
    fun onEmailChange(value: String) = _uiState.update { state ->
        state.copy(
            email = value,
            emailError = null,
            globalError = null,
            passwordCriteria = PasswordRules.evaluateCriteria(state.password, email = value)
        )
    }
    fun onPasswordChange(value: String) = _uiState.update { state ->
        state.copy(
            password = value,
            passwordError = null,
            globalError = null,
            passwordCriteria = PasswordRules.evaluateCriteria(value, email = state.email)
        )
    }
    fun onConfirmPasswordChange(value: String) = _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null, globalError = null) }
    fun onAgreedToTermsChange(value: Boolean) = _uiState.update { it.copy(agreedToTerms = value, termsError = null, globalError = null) }

    fun register() {
        val state = _uiState.value
        if (state.isLoading) return

        val ctx = ContextCompat.getContextForLanguage(GeceApp.instance)

        // Validasi lokal
        val nameError = if (state.name.isBlank()) ctx.getString(R.string.val_err_required) else null
        val phoneError = PhoneRules.validate(state.phone)
        val emailError = validateEmail(state.email, ctx)
        val passwordError = PasswordRules.findFirstViolation(state.password, email = state.email)?.toLocalizedString(ctx)
        val confirmError = if (state.confirmPassword != state.password) ctx.getString(R.string.val_err_password_confirm) else null
        val termsError = if (!state.agreedToTerms) "Anda harus menyetujui Syarat & Ketentuan." else null

        if (listOf(nameError, phoneError, emailError, passwordError, confirmError, termsError).any { it != null }) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    phoneError = phoneError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                    termsError = termsError
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, globalError = null) }

        viewModelScope.launch {
            val trimmedEmail = state.email.trim()
            when (val result = authRepository.register(
                name = state.name.trim(),
                phone = PhoneRules.normalize(state.phone),
                email = trimmedEmail,
                password = state.password
            )) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    authFlowHolder.startVerification(
                        email = trimmedEmail,
                        emailMasked = result.data.emailMasked,
                        resendAfterSeconds = result.data.resendAfterSeconds
                    )
                    _uiState.update { it.copy(isLoading = false, needsVerification = true) }
                }
                is Resource.Error -> {
                    val fName = result.fieldErrors["name"]
                    val fPhone = result.fieldErrors["phone"] ?: result.fieldErrors["no_hp"]
                    val fEmail = result.fieldErrors["email"]
                    val fPass = result.fieldErrors["password"]
                    val fConfirm = result.fieldErrors["password_confirmation"]
                    val hasFieldErr = fName != null || fPhone != null || fEmail != null || fPass != null || fConfirm != null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            nameError = fName,
                            phoneError = fPhone,
                            emailError = fEmail,
                            passwordError = fPass,
                            confirmPasswordError = fConfirm,
                            globalError = if (hasFieldErr) null else result.message
                        )
                    }
                }
            }
        }
    }

    /** Dipanggil setelah navigasi selesai. */
    fun onNavigated() {
        _uiState.update { it.copy(needsVerification = false) }
    }

    fun currentRedirect(): String? = _uiState.value.redirect

    fun currentProductId(): String? = _uiState.value.productId

    private fun validateEmail(email: String, ctx: android.content.Context): String? {
        val trimmed = email.trim()
        if (trimmed.isBlank()) return ctx.getString(R.string.auth_error_email_empty)
        return if (!EmailRules.isValidFormat(trimmed)) {
            ctx.getString(R.string.val_err_email_invalid)
        } else null
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            authFlowHolder: AuthFlowHolder
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                RegisterViewModel(
                    authRepository = authRepository,
                    authFlowHolder = authFlowHolder,
                    savedStateHandle = extras.createSavedStateHandle()
                ) as T
        }
    }
}
