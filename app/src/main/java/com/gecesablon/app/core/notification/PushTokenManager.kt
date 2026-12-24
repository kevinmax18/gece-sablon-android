package com.gecesablon.app.core.notification

import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.data.remote.GeceRemoteApi
import com.gecesablon.app.data.remote.dto.DeleteDeviceTokenRequestDto
import com.gecesablon.app.data.remote.dto.RegisterDeviceTokenRequestDto
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Mengelola siklus pendaftaran dan penghapusan token FCM ke server.
 * Token FCM TIDAK pernah disimpan di DataStore/Session dan TIDAK pernah dicatat di log.
 */
class PushTokenManager(
    private val api: GeceRemoteApi,
    private val sessionStore: SessionStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Mengambil token FCM saat ini dan mendaftarkannya ke server jika pengguna sedang login
     * dan sakelar notifikasi push aktif.
     */
    fun registerCurrentTokenIfAllowed() {
        scope.launch {
            try {
                if (!canRegister()) return@launch
                val token = fetchCurrentFcmToken() ?: return@launch
                sendRegisterToken(token)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                // Best effort; kegagalan pendaftaran tidak mengganggu alur utama aplikasi
            }
        }
    }

    /**
     * Mendaftarkan token FCM baru (dari onNewToken) bila pengguna sedang login
     * dan sakelar notifikasi push aktif.
     */
    fun registerTokenIfAllowed(token: String) {
        val cleanToken = token.trim()
        if (cleanToken.isEmpty()) return
        scope.launch {
            try {
                if (!canRegister()) return@launch
                sendRegisterToken(cleanToken)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                // Best effort
            }
        }
    }

    /**
     * Menghapus token dari server (best effort bila [bestEffortRemote] = true),
     * lalu menghapus token lokal FCM.
     * Dipanggil saat logout, sesi berakhir (401), atau sakelar push dimatikan.
     */
    suspend fun unregisterCurrentToken(bestEffortRemote: Boolean = true) {
        try {
            val token = fetchCurrentFcmToken()
            if (bestEffortRemote && !token.isNullOrBlank()) {
                try {
                    api.deleteDeviceToken(DeleteDeviceTokenRequestDto(token = token))
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Exception) {
                    // Best effort agar proses logout / matikan push tetap berlanjut
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            // Best effort
        } finally {
            deleteLocalFcmToken()
        }
    }

    private suspend fun canRegister(): Boolean {
        val session = sessionStore.session.firstOrNull() ?: return false
        if (session.token.isBlank()) return false
        return sessionStore.pushNotificationsEnabled.firstOrNull() ?: true
    }

    private suspend fun sendRegisterToken(token: String) {
        api.registerDeviceToken(
            RegisterDeviceTokenRequestDto(
                token = token,
                platform = PLATFORM_ANDROID
            )
        )
    }

    private suspend fun fetchCurrentFcmToken(): String? = suspendCancellableCoroutine { cont ->
        try {
            FirebaseMessaging.getInstance().token
                .addOnCompleteListener { task ->
                    if (!cont.isActive) return@addOnCompleteListener
                    if (task.isSuccessful) {
                        cont.resume(task.result?.trim()?.takeIf { it.isNotEmpty() })
                    } else {
                        cont.resume(null)
                    }
                }
        } catch (_: Exception) {
            if (cont.isActive) cont.resume(null)
        }
    }

    private suspend fun deleteLocalFcmToken() = suspendCancellableCoroutine { cont ->
        try {
            FirebaseMessaging.getInstance().deleteToken()
                .addOnCompleteListener {
                    if (cont.isActive) cont.resume(Unit)
                }
        } catch (_: Exception) {
            if (cont.isActive) cont.resume(Unit)
        }
    }

    companion object {
        private const val PLATFORM_ANDROID = "android"
    }
}
