package com.gecesablon.app.ui.owner.admin

import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.GeceApp
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.util.AccountRules
import com.gecesablon.app.core.util.PasswordRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.AdminAccount
import com.gecesablon.app.data.repository.AccountRepository
import com.gecesablon.app.ui.components.toLocalizedString
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OwnerAdminDetailUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val admin: AdminAccount? = null,
    val editedName: String = "",
    val nameError: String? = null,
    val isSavingName: Boolean = false,
    val isTogglingStatus: Boolean = false,
    val showStatusDialog: Boolean = false,
    val newPasswordInput: String = "",
    val newPasswordError: String? = null,
    val passwordCriteria: PasswordRules.CriteriaStatus = PasswordRules.CriteriaStatus(),
    val isNewPasswordVisible: Boolean = false,
    val isResettingPassword: Boolean = false,
    val errorMessage: String? = null,
    val successSnackbarMessage: String? = null
)

class OwnerAdminDetailViewModel(
    private val accountRepository: AccountRepository,
    private val sessionStore: SessionStore,
    private val accountId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerAdminDetailUiState())
    val uiState: StateFlow<OwnerAdminDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    fun loadDetail(isRefresh: Boolean = false) {
        viewModelScope.launch {
            val hasData = _uiState.value.admin != null
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh || !hasData,
                    isRefreshing = isRefresh && hasData,
                    errorMessage = null
                )
            }
            val session = sessionStore.session.firstOrNull()
            if (session == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = "Sesi Owner tidak ditemukan."
                    )
                }
                return@launch
            }

            when (val result = accountRepository.getAdminById(accountId, session)) {
                is Resource.Success -> {
                    val acc = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            admin = acc,
                            editedName = acc.name,
                            passwordCriteria = PasswordRules.evaluateCriteria(
                                password = it.newPasswordInput,
                                email = acc.email
                            ),
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = result.message)
                    }
                }
                is Resource.Loading -> { /* no-op */ }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(editedName = value, nameError = null) }
    }

    fun saveName() {
        val nameErr = AccountRules.validasiNama(_uiState.value.editedName)
        if (nameErr != null) {
            _uiState.update { it.copy(nameError = nameErr) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingName = true, errorMessage = null) }
            val session = sessionStore.session.firstOrNull() ?: return@launch
            val res = accountRepository.ubahNama(session, accountId, _uiState.value.editedName.trim())
            when (res) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSavingName = false,
                            admin = it.admin?.copy(name = it.editedName.trim()),
                            successSnackbarMessage = "Nama berhasil diperbarui."
                        )
                    }
                }
                is Resource.Error -> {
                    val nameErr = res.fieldErrors["name"]
                    _uiState.update {
                        it.copy(
                            isSavingName = false,
                            nameError = nameErr,
                            errorMessage = if (nameErr == null) res.message else null
                        )
                    }
                }
                is Resource.Loading -> { /* no-op */ }
            }
        }
    }

    fun showStatusDialog(show: Boolean) {
        _uiState.update { it.copy(showStatusDialog = show) }
    }

    fun toggleStatus() {
        val currentAdmin = _uiState.value.admin ?: return
        val targetStatus = !currentAdmin.isActive

        viewModelScope.launch {
            _uiState.update { it.copy(isTogglingStatus = true, showStatusDialog = false, errorMessage = null) }
            val session = sessionStore.session.firstOrNull() ?: return@launch
            val res = accountRepository.setAktif(session, accountId, targetStatus)
            when (res) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isTogglingStatus = false,
                            admin = currentAdmin.copy(isActive = targetStatus),
                            successSnackbarMessage = if (targetStatus) "Akun berhasil diaktifkan." else "Akun dinonaktifkan."
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isTogglingStatus = false, errorMessage = res.message) }
                }
                is Resource.Loading -> { /* no-op */ }
            }
        }
    }

    fun onNewPasswordChange(value: String) {
        _uiState.update { state ->
            state.copy(
                newPasswordInput = value,
                newPasswordError = null,
                passwordCriteria = PasswordRules.evaluateCriteria(
                    password = value,
                    email = state.admin?.email
                )
            )
        }
    }

    fun toggleNewPasswordVisibility() {
        _uiState.update { it.copy(isNewPasswordVisible = !it.isNewPasswordVisible) }
    }

    fun resetPassword() {
        val ctx = ContextCompat.getContextForLanguage(GeceApp.instance)
        val state = _uiState.value
        val passErr = PasswordRules.findFirstViolation(
            password = state.newPasswordInput,
            email = state.admin?.email
        )?.toLocalizedString(ctx)
        if (passErr != null) {
            _uiState.update { it.copy(newPasswordError = passErr) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isResettingPassword = true, errorMessage = null) }
            val session = sessionStore.session.firstOrNull() ?: return@launch
            val res = accountRepository.aturUlangPassword(
                actor = session,
                accountId = accountId,
                newPassword = _uiState.value.newPasswordInput
            )
            when (res) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isResettingPassword = false,
                            newPasswordInput = "",
                            passwordCriteria = PasswordRules.CriteriaStatus(),
                            successSnackbarMessage = "Kata sandi berhasil diatur ulang."
                        )
                    }
                }
                is Resource.Error -> {
                    val passFieldErr = res.fieldErrors["password"]
                    _uiState.update {
                        it.copy(
                            isResettingPassword = false,
                            newPasswordError = passFieldErr,
                            errorMessage = if (passFieldErr == null) res.message else null
                        )
                    }
                }
                is Resource.Loading -> { /* no-op */ }
            }
        }
    }

    fun clearSnackbarMessage() {
        _uiState.update { it.copy(successSnackbarMessage = null) }
    }

    companion object {
        fun factory(
            accountRepository: AccountRepository,
            sessionStore: SessionStore,
            accountId: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OwnerAdminDetailViewModel(
                    accountRepository = accountRepository,
                    sessionStore = sessionStore,
                    accountId = accountId
                ) as T
            }
        }
    }
}
