package com.gecesablon.app.ui.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.AppNotification
import com.gecesablon.app.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationUiState(
    val items: List<AppNotification> = emptyList(),
    val unreadCount: Int = 0,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isMarkingAll: Boolean = false,
    val errorMessage: String? = null
)

class NotificationViewModel(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    init {
        loadNotifications(isRefresh = false)
    }

    fun loadNotifications(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                if (isRefresh) {
                    it.copy(isRefreshing = true, errorMessage = null)
                } else {
                    it.copy(isLoading = true, errorMessage = null)
                }
            }
            when (val result = notificationRepository.getNotifications()) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            items = result.data.items,
                            unreadCount = result.data.unreadCount,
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
                            errorMessage = result.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun markAsRead(notification: AppNotification) {
        if (!notification.isUnread) return
        viewModelScope.launch {
            // Optimistic update
            _uiState.update { state ->
                val updated = state.items.map {
                    if (it.id == notification.id) it.copy(readAt = "read") else it
                }
                state.copy(
                    items = updated,
                    unreadCount = (state.unreadCount - 1).coerceAtLeast(0)
                )
            }
            notificationRepository.markAsRead(notification.id)
            notificationRepository.refreshUnreadCount()
        }
    }

    fun markAllAsRead() {
        if (_uiState.value.unreadCount <= 0 || _uiState.value.isMarkingAll) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMarkingAll = true) }
            when (notificationRepository.markAllAsRead()) {
                is Resource.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            items = state.items.map {
                                if (it.isUnread) it.copy(readAt = "read") else it
                            },
                            unreadCount = 0,
                            isMarkingAll = false
                        )
                    }
                }
                is Resource.Error, is Resource.Loading -> {
                    _uiState.update { it.copy(isMarkingAll = false) }
                }
            }
        }
    }

    companion object {
        fun factory(notificationRepository: NotificationRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return NotificationViewModel(notificationRepository) as T
                }
            }
    }
}
