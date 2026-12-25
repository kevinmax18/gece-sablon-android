package com.gecesablon.app.ui.auth

import android.os.Build
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.util.EmailRules
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.repository.AuthRepository
import com.gecesablon.app.data.repository.LoginResult
import com.gecesablon.app.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UiState untuk layar Login.
 * @param loginSuccess       Sesi hasil login; non-null memicu navigasi di UI.
 * @param needsVerification  True jika akun belum terverifikasi (403 EMAIL_NOT_VERIFIED).
 * @param redirect           Nilai redirect diteruskan ke callback navigasi (hanya nilai valid dari Routes.VALID_REDIRECTS).
 */
data class LoginUiState(
    val identifier: String = "",
    val password: String = "",
    val emailError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Session? = null,
    val needsVerification: Boolean = false,
    val redirect: String? = null,
    val productId: String? = null
)

/**
 * ViewModel untuk LoginScreen.
 * Role sepenuhnya ditentukan oleh repository; tidak ada input role dari UI.
 */
class LoginViewModel(
    private val authRepository: AuthRepository,
    private val sessionStore: SessionStore,
    private val authFlowHolder: AuthFlowHolder,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    val authSuccessMessageResId: StateFlow<Int?> = authFlowHolder.authSuccessMessageResId

    init {
        // Validasi redirect — hanya nilai dalam VALID_REDIRECTS yang diterima
        val raw = savedStateHandle.get<String>("redirect")
        val safeRedirect = if (raw != null && raw in Routes.VALID_REDIRECTS) raw else null
        val rawProductId = savedStateHandle.get<String>("productId")
        _uiState.update { it.copy(redirect = safeRedirect, productId = rawProductId) }
    }

    fun onIdentifierChange(value: String) {
        _uiState.update { it.copy(identifier = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun login(emptyEmailError: String, invalidEmailError: String) {
        val state = _uiState.value
        if (state.isLoading) return

        val trimmedEmail = state.identifier.trim()
        val emailValidationError = when {
            trimmedEmail.isBlank() -> emptyEmailError
            !EmailRules.isValidFormat(trimmedEmail) -> invalidEmailError
            else -> null
        }
        if (emailValidationError != null) {
            _uiState.update { it.copy(emailError = emailValidationError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, emailError = null, errorMessage = null) }

        viewModelScope.launch {
            when (val result = authRepository.login(
                email = trimmedEmail,
                password = state.password,
                deviceName = Build.MODEL
            )) {
                is LoginResult.Success -> {
                    sessionStore.saveSession(result.session)
                    _uiState.update { it.copy(isLoading = false, loginSuccess = result.session) }
                }
                is LoginResult.EmailNotVerified -> {
                    authFlowHolder.startVerification(
                        email = trimmedEmail,
                        emailMasked = result.challenge.emailMasked,
                        resendAfterSeconds = result.challenge.resendAfterSeconds
                    )
                    _uiState.update { it.copy(isLoading = false, needsVerification = true) }
                }
                is LoginResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun clearSuccessMessage() {
        authFlowHolder.clearSuccessMessage()
    }

    /** Dipanggil setelah navigasi selesai agar event tidak diproses dua kali. */
    fun onNavigated() {
        _uiState.update { it.copy(loginSuccess = null, needsVerification = false) }
    }

    /** Redirect saat ini — diteruskan ke Register jika pengguna berpindah ke Register. */
    fun currentRedirect(): String? = _uiState.value.redirect

    /** ProductId saat ini — diteruskan ke Register jika pengguna berpindah ke Register. */
    fun currentProductId(): String? = _uiState.value.productId

    companion object {
        fun factory(
            authRepository: AuthRepository,
            sessionStore: SessionStore,
            authFlowHolder: AuthFlowHolder
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                LoginViewModel(
                    authRepository = authRepository,
                    sessionStore = sessionStore,
                    authFlowHolder = authFlowHolder,
                    savedStateHandle = extras.createSavedStateHandle()
                ) as T
        }
    }
}
