package com.gecesablon.app.core.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.gecesablon.app.MainActivity
import com.gecesablon.app.R
import com.gecesablon.app.core.util.NotificationTextKind
import com.gecesablon.app.core.util.PushNotificationPayload
import com.gecesablon.app.core.util.PushTapData
import java.util.Locale

/**
 * Helper untuk membuat channel notifikasi tunggal, membentuk notifikasi sistem sesuai bahasa terpilih,
 * dan membaca extra intent ketika notifikasi diketuk.
 */
object PushNotificationHelper {

    const val CHANNEL_ID = "gece_notifications"

    const val EXTRA_PUSH_TYPE = "gece_push_type"
    const val EXTRA_PUSH_ORDER_ID = "gece_push_order_id"
    const val EXTRA_PUSH_NOTIFICATION_ID = "gece_push_notification_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val localized = localizedContext(context)
        val channel = NotificationChannel(
            CHANNEL_ID,
            localized.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = localized.getString(R.string.notification_channel_desc)
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.createNotificationChannel(channel)
    }

    fun showNotification(context: Context, payload: PushNotificationPayload) {
        ensureChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val localized = localizedContext(context)
        val content = payload.content

        val title = when (content.kind) {
            NotificationTextKind.ORDER_STATUS ->
                localized.getString(R.string.notification_type_order_status_title)
            NotificationTextKind.ORDER_CANCELLED ->
                localized.getString(R.string.notification_type_order_cancelled_title)
            NotificationTextKind.ORDER_NEW ->
                localized.getString(R.string.notification_type_order_new_title)
            NotificationTextKind.STOCK_LOW ->
                localized.getString(R.string.notification_type_stock_low_title)
            NotificationTextKind.UNKNOWN -> return
        }

        val body = when (content.kind) {
            NotificationTextKind.ORDER_STATUS -> localized.getString(
                R.string.notification_type_order_status_body,
                content.orderCode,
                content.statusCode
            )
            NotificationTextKind.ORDER_CANCELLED -> localized.getString(
                R.string.notification_type_order_cancelled_body,
                content.orderCode
            )
            NotificationTextKind.ORDER_NEW -> localized.getString(
                R.string.notification_type_order_new_body,
                content.orderCode
            )
            NotificationTextKind.STOCK_LOW -> localized.getString(
                R.string.notification_type_stock_low_body,
                content.itemName,
                content.stockQuantity
            )
            NotificationTextKind.UNKNOWN -> return
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_PUSH_TYPE, payload.type)
            payload.orderId?.let { putExtra(EXTRA_PUSH_ORDER_ID, it) }
            payload.notificationId?.let { putExtra(EXTRA_PUSH_NOTIFICATION_ID, it) }
        }

        val notificationIdInt = buildNotificationId(payload)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationIdInt,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationIdInt, notification)
        } catch (_: SecurityException) {
            // Izin notifikasi dicabut saat proses berlangsung
        }
    }

    fun extractPushTap(intent: Intent?): PushTapData? {
        if (intent == null) return null
        val type = intent.getStringExtra(EXTRA_PUSH_TYPE)?.trim().orEmpty()
        if (type.isEmpty()) return null
        val orderId = intent.getStringExtra(EXTRA_PUSH_ORDER_ID)?.trim()?.takeIf { it.isNotEmpty() }
        val notificationId = intent.getStringExtra(EXTRA_PUSH_NOTIFICATION_ID)?.trim()?.takeIf { it.isNotEmpty() }
        return PushTapData(
            type = type,
            orderId = orderId,
            notificationId = notificationId
        )
    }

    fun clearPushTapExtras(intent: Intent?) {
        if (intent == null) return
        intent.removeExtra(EXTRA_PUSH_TYPE)
        intent.removeExtra(EXTRA_PUSH_ORDER_ID)
        intent.removeExtra(EXTRA_PUSH_NOTIFICATION_ID)
    }

    private fun buildNotificationId(payload: PushNotificationPayload): Int {
        val seed = payload.notificationId
            ?: "${payload.type}:${payload.orderId.orEmpty()}:${System.currentTimeMillis()}"
        return seed.hashCode() and 0x7FFFFFFF
    }

    /**
     * Membuat Context sesuai locale aplikasi yang dipilih pengguna (Indonesia/Inggris)
     * agar teks notifikasi dari background service tetap mengikuti bahasa aplikasi.
     */
    private fun localizedContext(context: Context): Context {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        val targetLocale: Locale = if (!appLocales.isEmpty) {
            appLocales[0] ?: return context
        } else {
            return context
        }
        val config = Configuration(context.resources.configuration).apply {
            setLocale(targetLocale)
        }
        return context.createConfigurationContext(config)
    }
}
