package com.gecesablon.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.util.DeviceSessionRules
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.DeviceSession
import com.gecesablon.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveSessionsUiState(
    val sessions: List<DeviceSession> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val actionError: String? = null,
    val actionSuccess: String? = null,
    val revokingSessionId: String? = null,
    val isRevokingOthers: Boolean = false,
    val sessionToRevoke: DeviceSession? = null,
    val showRevokeOthersDialog: Boolean = false
) {
    val otherSessionsCount: Int
        get() = DeviceSessionRules.countOtherSessions(sessions)

    val isBusy: Boolean
        get() = revokingSessionId != null || isRevokingOthers
}

/**
 * ViewModel bersama layar "Perangkat Masuk" (semua peran yang login).
 */
class ActiveSessionsViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActiveSessionsUiState())
    val uiState: StateFlow<ActiveSessionsUiState> = _uiState.asStateFlow()

    init {
        loadSessions(isRefresh = false)
    }

    fun loadSessions(isRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isRefreshing || (current.isLoading && current.sessions.isNotEmpty())) return

        _uiState.update {
            it.copy(
                isLoading = !isRefresh && it.sessions.isEmpty(),
                isRefreshing = isRefresh,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            when (val res = authRepository.getSessions()) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    val sorted = DeviceSessionRules.sortSessions(res.data)
                    _uiState.update {
                        it.copy(
                            sessions = sorted,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun requestRevokeSession(session: DeviceSession) {
        if (session.isCurrent || _uiState.value.isBusy) return
        _uiState.update { it.copy(sessionToRevoke = session) }
    }

    fun dismissRevokeSessionDialog() {
        _uiState.update { it.copy(sessionToRevoke = null) }
    }

    fun confirmRevokeSession(successMessage: String) {
        val target = _uiState.value.sessionToRevoke ?: return
        if (_uiState.value.isBusy) return

        _uiState.update {
            it.copy(
                sessionToRevoke = null,
                revokingSessionId = target.id,
                actionError = null,
                actionSuccess = null
            )
        }

        viewModelScope.launch {
            when (val res = authRepository.revokeSession(target.id)) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            sessions = state.sessions.filterNot { it.id == target.id },
                            revokingSessionId = null,
                            actionSuccess = successMessage
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            revokingSessionId = null,
                            actionError = res.message
                        )
                    }
                }
            }
        }
    }

    fun requestRevokeOthers() {
        if (_uiState.value.otherSessionsCount == 0 || _uiState.value.isBusy) return
        _uiState.update { it.copy(showRevokeOthersDialog = true) }
    }

    fun dismissRevokeOthersDialog() {
        _uiState.update { it.copy(showRevokeOthersDialog = false) }
    }

    fun confirmRevokeOthers(successMessage: String) {
        if (_uiState.value.isBusy) return

        _uiState.update {
            it.copy(
                showRevokeOthersDialog = false,
                isRevokingOthers = true,
                actionError = null,
                actionSuccess = null
            )
        }

        viewModelScope.launch {
            when (val res = authRepository.revokeOtherSessions()) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            sessions = state.sessions.filter { it.isCurrent },
                            isRevokingOthers = false,
                            actionSuccess = successMessage
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isRevokingOthers = false,
                            actionError = res.message
                        )
                    }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(actionError = null, actionSuccess = null) }
    }

    companion object {
        fun factory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ActiveSessionsViewModel(authRepository = authRepository) as T
                }
            }
    }
}
