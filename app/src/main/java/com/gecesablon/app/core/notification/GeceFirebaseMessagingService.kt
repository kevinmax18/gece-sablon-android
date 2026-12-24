package com.gecesablon.app.core.notification

import com.gecesablon.app.GeceApp
import com.gecesablon.app.core.util.PushNotificationPayloadParser
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking

/**
 * Service penerima pesan data dan pembaruan token Firebase Cloud Messaging.
 * Tidak mencatat token maupun isi payload di log.
 */
class GeceFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val app = application as? GeceApp ?: return
        app.container.pushTokenManager.registerTokenIfAllowed(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        if (data.isEmpty()) return

        val payload = PushNotificationPayloadParser.parse(data) ?: return

        val app = application as? GeceApp
        if (app != null) {
            val allowed = runBlocking {
                try {
                    val hasSession = app.container.sessionStore.session.firstOrNull() != null
                    val pushEnabled = app.container.sessionStore.pushNotificationsEnabled.firstOrNull() ?: true
                    hasSession && pushEnabled
                } catch (_: Exception) {
                    false
                }
            }
            if (!allowed) return
        }

        PushNotificationHelper.showNotification(applicationContext, payload)
    }
}
