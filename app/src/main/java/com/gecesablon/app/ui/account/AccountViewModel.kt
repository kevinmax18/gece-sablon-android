package com.gecesablon.app.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.notification.PushTokenManager
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.repository.AuthRepository
import com.gecesablon.app.data.repository.DeleteAccountResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UiState bersama untuk layar profil/akun (Customer ProfileScreen,
 * AdminAccountScreen, OwnerAccountScreen).
 * Email & phone hanya disimpan di memori UiState layar (tidak di SessionStore/DataStore/log).
 * @param logoutDone true setelah logout selesai; memicu navigasi ke Welcome.
 */
data class AccountUiState(
    val name: String = "",
    val role: Role? = null,
    val email: String? = null,
    val phone: String? = null,
    val avatarPath: String? = null,
    val hasLoadedProfile: Boolean = false,
    val isProfileLoading: Boolean = false,
    val isProfileRefreshing: Boolean = false,
    val profileError: String? = null,
    val showLogoutDialog: Boolean = false,
    val logoutDone: Boolean = false,
    val showDeleteAccountDialog: Boolean = false,
    val deleteAccountPassword: String = "",
    val isDeletingAccount: Boolean = false,
    val deleteAccountError: String? = null,
    val accountDeletedDone: Boolean = false
)

/**
 * ViewModel bersama untuk ProfileScreen, AdminAccountScreen, dan OwnerAccountScreen.
 * Membaca sesi dari SessionStore, memuat profil dari GET /api/me, dan menangani logout.
 */
class AccountViewModel(
    private val authRepository: AuthRepository,
    private val sessionStore: SessionStore,
    private val pushTokenManager: PushTokenManager? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.profile.collect { profile ->
                if (profile != null) {
                    _uiState.update { state ->
                        state.copy(
                            name = profile.name,
                            role = profile.role,
                            email = profile.email,
                            phone = profile.phone,
                            avatarPath = profile.avatarPath,
                            hasLoadedProfile = true
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            sessionStore.session.collect { session ->
                _uiState.update { state ->
                    if (session == null) {
                        state.copy(
                            name = "",
                            role = null,
                            email = null,
                            phone = null,
                            avatarPath = null,
                            hasLoadedProfile = false,
                            isProfileLoading = false,
                            isProfileRefreshing = false,
                            profileError = null
                        )
                    } else {
                        state.copy(
                            name = session.name.ifBlank { state.name },
                            role = state.role ?: session.role
                        )
                    }
                }
            }
        }
    }

    fun loadProfile(isRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isProfileLoading || current.isProfileRefreshing) return

        val showPullRefresh = isRefresh && current.hasLoadedProfile
        _uiState.update {
            it.copy(
                isProfileLoading = !showPullRefresh,
                isProfileRefreshing = showPullRefresh,
                profileError = null
            )
        }

        viewModelScope.launch {
            if (sessionStore.session.firstOrNull() == null) {
                _uiState.update {
                    it.copy(
                        isProfileLoading = false,
                        isProfileRefreshing = false
                    )
                }
                return@launch
            }

            when (val result = authRepository.getProfile()) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    val profile = result.data
                    _uiState.update {
                        it.copy(
                            name = profile.name,
                            role = profile.role,
                            email = profile.email,
                            phone = profile.phone,
                            avatarPath = profile.avatarPath,
                            hasLoadedProfile = true,
                            isProfileLoading = false,
                            isProfileRefreshing = false,
                            profileError = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isProfileLoading = false,
                            isProfileRefreshing = false,
                            profileError = result.message
                        )
                    }
                }
            }
        }
    }

    fun showLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = true) }
    }

    fun dismissLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = false) }
    }

    fun logout() {
        _uiState.update { it.copy(showLogoutDialog = false) }
        viewModelScope.launch {
            pushTokenManager?.unregisterCurrentToken(bestEffortRemote = true)
            authRepository.logout()
            sessionStore.clearSession()
            _uiState.update { it.copy(logoutDone = true) }
        }
    }

    /** Dipanggil setelah navigasi ke Welcome selesai. */
    fun onLogoutNavigated() {
        _uiState.update { it.copy(logoutDone = false) }
    }

    fun showDeleteAccountDialog() {
        if (_uiState.value.role != Role.CUSTOMER) return
        _uiState.update {
            it.copy(
                showDeleteAccountDialog = true,
                deleteAccountPassword = "",
                deleteAccountError = null
            )
        }
    }

    fun dismissDeleteAccountDialog() {
        if (_uiState.value.isDeletingAccount) return
        _uiState.update {
            it.copy(
                showDeleteAccountDialog = false,
                deleteAccountPassword = "",
                deleteAccountError = null
            )
        }
    }

    fun onDeleteAccountPasswordChange(value: String) {
        _uiState.update { it.copy(deleteAccountPassword = value, deleteAccountError = null) }
    }

    fun confirmDeleteAccount(emptyPasswordError: String) {
        val current = _uiState.value
        if (current.role != Role.CUSTOMER || current.isDeletingAccount) return
        if (current.deleteAccountPassword.isBlank()) {
            _uiState.update { it.copy(deleteAccountError = emptyPasswordError) }
            return
        }

        _uiState.update { it.copy(isDeletingAccount = true, deleteAccountError = null) }
        viewModelScope.launch {
            when (val res = authRepository.deleteMyAccount(current.deleteAccountPassword)) {
                is DeleteAccountResult.Success -> {
                    pushTokenManager?.unregisterCurrentToken(bestEffortRemote = false)
                    authRepository.clearProfile()
                    sessionStore.clearSession()
                    _uiState.update {
                        it.copy(
                            isDeletingAccount = false,
                            showDeleteAccountDialog = false,
                            deleteAccountPassword = "",
                            deleteAccountError = null,
                            accountDeletedDone = true
                        )
                    }
                }
                is DeleteAccountResult.ActiveOrders -> {
                    _uiState.update {
                        it.copy(
                            isDeletingAccount = false,
                            deleteAccountError = res.message
                        )
                    }
                }
                is DeleteAccountResult.PasswordError -> {
                    _uiState.update {
                        it.copy(
                            isDeletingAccount = false,
                            deleteAccountError = res.message
                        )
                    }
                }
                is DeleteAccountResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isDeletingAccount = false,
                            deleteAccountError = res.message
                        )
                    }
                }
            }
        }
    }

    fun onAccountDeletedNavigated() {
        _uiState.update { it.copy(accountDeletedDone = false) }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            sessionStore: SessionStore,
            pushTokenManager: PushTokenManager? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                AccountViewModel(
                    authRepository = authRepository,
                    sessionStore = sessionStore,
                    pushTokenManager = pushTokenManager
                ) as T
        }
    }
}
