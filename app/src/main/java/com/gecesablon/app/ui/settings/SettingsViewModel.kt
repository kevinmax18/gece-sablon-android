package com.gecesablon.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.core.notification.PushTokenManager
import com.gecesablon.app.data.model.LanguageMode
import com.gecesablon.app.data.model.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel bersama untuk layar Pengaturan (bahasa, tema, dan notifikasi push).
 */
class SettingsViewModel(
    private val sessionStore: SessionStore,
    private val pushTokenManager: PushTokenManager? = null
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        sessionStore.languageMode,
        sessionStore.themeMode,
        sessionStore.pushNotificationsEnabled,
        sessionStore.session
    ) { languageMode, themeMode, pushEnabled, session ->
        SettingsUiState(
            languageMode = languageMode,
            themeMode = themeMode,
            pushNotificationsEnabled = pushEnabled,
            isLoggedIn = session != null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setLanguageMode(mode: LanguageMode) {
        viewModelScope.launch {
            sessionStore.setLanguageMode(mode)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            sessionStore.setThemeMode(mode)
        }
    }

    fun setPushNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            sessionStore.setPushNotificationsEnabled(enabled)
            if (enabled) {
                pushTokenManager?.registerCurrentTokenIfAllowed()
            } else {
                pushTokenManager?.unregisterCurrentToken(bestEffortRemote = true)
            }
        }
    }

    companion object {
        fun factory(
            sessionStore: SessionStore,
            pushTokenManager: PushTokenManager? = null
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(
                        sessionStore = sessionStore,
                        pushTokenManager = pushTokenManager
                    ) as T
                }
            }
    }
}
