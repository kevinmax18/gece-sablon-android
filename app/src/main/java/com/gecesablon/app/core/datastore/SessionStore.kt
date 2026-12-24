package com.gecesablon.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gecesablon.app.core.util.AppPreferencesRules
import com.gecesablon.app.data.model.LanguageMode
import com.gecesablon.app.data.model.Role
import com.gecesablon.app.data.model.Session
import com.gecesablon.app.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "gece_session_prefs")

/**
 * SessionStore mengelola persistensi data sesi lokal (token, role, nama, userId) dan penanda onboarding
 * via DataStore Preferences. Tidak menyimpan password, email, atau nomor HP.
 * Sesi dianggap valid hanya jika token DAN role keduanya tersedia.
 */
class SessionStore(private val context: Context) {

    private object PreferencesKeys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val USER_TOKEN = stringPreferencesKey("user_token")
        val USER_ROLE = stringPreferencesKey("user_role")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_ID = stringPreferencesKey("user_id")
        val LANGUAGE_MODE = stringPreferencesKey("language_mode")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PUSH_NOTIFICATIONS_ENABLED = booleanPreferencesKey("push_notifications_enabled")
        val NOTIFICATION_PROMPT_SHOWN = booleanPreferencesKey("notification_prompt_shown")
    }

    val isOnboardingCompleted: Flow<Boolean> = context.sessionDataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false
        }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = completed
        }
    }

    /**
     * Flow sesi aktif. Emit Session jika token DAN role ada; emit null selain itu.
     * Digunakan oleh SplashScreen dan AccountViewModel untuk membaca status login.
     */
    val session: Flow<Session?> = context.sessionDataStore.data
        .map { preferences ->
            val token = preferences[PreferencesKeys.USER_TOKEN]
            val roleStr = preferences[PreferencesKeys.USER_ROLE]
            val name = preferences[PreferencesKeys.USER_NAME] ?: ""
            val userId = preferences[PreferencesKeys.USER_ID] ?: ""
            if (token.isNullOrBlank() || roleStr.isNullOrBlank()) return@map null
            val role = try {
                Role.valueOf(roleStr)
            } catch (e: IllegalArgumentException) {
                return@map null
            }
            Session(token = token, role = role, name = name, userId = userId)
        }

    /**
     * Simpan sesi baru secara atomik (token + role + nama + userId dalam satu transaksi).
     * Dipanggil oleh AuthRepository setelah login atau register berhasil.
     */
    suspend fun saveSession(session: Session) {
        context.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_TOKEN] = session.token
            preferences[PreferencesKeys.USER_ROLE] = session.role.name
            preferences[PreferencesKeys.USER_NAME] = session.name
            preferences[PreferencesKeys.USER_ID] = session.userId
        }
    }

    /**
     * Memperbarui nama pengguna di sesi lokal setelah edit profil berhasil.
     */
    suspend fun updateUserName(name: String) {
        context.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_NAME] = name
        }
    }

    /**
     * Hapus sesi (token, role, nama, userId) tanpa menyentuh penanda onboarding.
     * Dipanggil saat pengguna logout.
     */
    suspend fun clearSession() {
        context.sessionDataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.USER_TOKEN)
            preferences.remove(PreferencesKeys.USER_ROLE)
            preferences.remove(PreferencesKeys.USER_NAME)
            preferences.remove(PreferencesKeys.USER_ID)
        }
    }

    val languageMode: Flow<LanguageMode> = context.sessionDataStore.data
        .map { preferences ->
            AppPreferencesRules.parseLanguageMode(preferences[PreferencesKeys.LANGUAGE_MODE])
        }

    suspend fun setLanguageMode(mode: LanguageMode) {
        context.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE_MODE] = mode.name
        }
    }

    val themeMode: Flow<ThemeMode> = context.sessionDataStore.data
        .map { preferences ->
            AppPreferencesRules.parseThemeMode(preferences[PreferencesKeys.THEME_MODE])
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode.name
        }
    }

    /**
     * Preferensi aktif/nonaktif notifikasi push FCM (default: aktif).
     * Token FCM sendiri TIDAK pernah disimpan di DataStore.
     */
    val pushNotificationsEnabled: Flow<Boolean> = context.sessionDataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.PUSH_NOTIFICATIONS_ENABLED] ?: true
        }

    suspend fun setPushNotificationsEnabled(enabled: Boolean) {
        context.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.PUSH_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    /**
     * Penanda apakah dialog penjelasan izin POST_NOTIFICATIONS sudah pernah ditampilkan.
     */
    val notificationPromptShown: Flow<Boolean> = context.sessionDataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.NOTIFICATION_PROMPT_SHOWN] ?: false
        }

    suspend fun setNotificationPromptShown(shown: Boolean) {
        context.sessionDataStore.edit { preferences ->
            preferences[PreferencesKeys.NOTIFICATION_PROMPT_SHOWN] = shown
        }
    }
}
