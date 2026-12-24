package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.AppNotification
import com.gecesablon.app.data.model.Role

/**
 * Payload terstruktur hasil parsing pesan data FCM.
 */
data class PushNotificationPayload(
    val type: String,
    val notificationId: String?,
    val orderId: String?,
    val content: NotificationMappedContent
)

/**
 * Tujuan navigasi saat notifikasi sistem diketuk.
 */
sealed interface PushNavigationDestination {
    data object Login : PushNavigationDestination
    data object Notifications : PushNavigationDestination
    data class CustomerOrderDetail(val orderId: String) : PushNavigationDestination
    data class StaffOrderDetail(val orderId: String) : PushNavigationDestination
    data object StaffStock : PushNavigationDestination
}

/**
 * Data ketukan notifikasi yang diteruskan dari Intent ke lapisan navigasi.
 */
data class PushTapData(
    val type: String,
    val orderId: String?,
    val notificationId: String?
)

/**
 * Parser murni payload pesan data FCM tanpa dependensi Android.
 * Memakai ulang [NotificationMapper] agar konsisten dengan notifikasi dalam aplikasi.
 */
object PushNotificationPayloadParser {

    const val KEY_TYPE = "type"
    const val KEY_ORDER_CODE = "order_code"
    const val KEY_ORDER_ID = "order_id"
    const val KEY_ITEM_NAME = "item_name"
    const val KEY_JUMLAH = "jumlah"
    const val KEY_STATUS = "status"
    const val KEY_NOTIFICATION_ID = "notification_id"

    /**
     * Menguraikan map data FCM menjadi [PushNotificationPayload].
     * Mengembalikan `null` jika `type` kosong atau tidak dikenal agar diabaikan tanpa crash.
     */
    fun parse(data: Map<String, String>): PushNotificationPayload? {
        val rawType = data[KEY_TYPE]?.trim().orEmpty()
        if (rawType.isEmpty()) return null

        val notificationId = data[KEY_NOTIFICATION_ID]?.trim()?.takeIf { it.isNotEmpty() }
        val orderId = data[KEY_ORDER_ID]?.trim()?.takeIf { it.isNotEmpty() }

        val mapped = NotificationMapper.map(
            AppNotification(
                id = notificationId.orEmpty(),
                type = rawType,
                data = data,
                orderId = orderId,
                readAt = null,
                createdAt = ""
            )
        )

        if (mapped.kind == NotificationTextKind.UNKNOWN) return null

        return PushNotificationPayload(
            type = rawType.uppercase(),
            notificationId = notificationId,
            orderId = mapped.orderId,
            content = mapped
        )
    }

    /**
     * Menentukan tujuan navigasi berdasarkan peran aktif dan payload notifikasi yang diketuk.
     * Bila belum login ([role] == null), selalu diarahkan ke Login.
     */
    fun resolveDestination(
        role: Role?,
        tap: PushTapData
    ): PushNavigationDestination {
        if (role == null) return PushNavigationDestination.Login

        val rawType = tap.type.trim().uppercase()
        val orderId = tap.orderId?.trim()?.takeIf { it.isNotEmpty() }

        val mapped = NotificationMapper.map(
            AppNotification(
                id = tap.notificationId.orEmpty(),
                type = rawType,
                data = emptyMap(),
                orderId = orderId,
                readAt = null,
                createdAt = ""
            )
        )

        return when (mapped.target) {
            NotificationTarget.ORDER_DETAIL -> {
                val validOrderId = mapped.orderId
                if (validOrderId.isNullOrBlank()) {
                    PushNavigationDestination.Notifications
                } else when (role) {
                    Role.CUSTOMER -> PushNavigationDestination.CustomerOrderDetail(validOrderId)
                    Role.ADMIN, Role.OWNER -> PushNavigationDestination.StaffOrderDetail(validOrderId)
                }
            }

            NotificationTarget.STOCK_LIST -> {
                if (role == Role.ADMIN || role == Role.OWNER) {
                    PushNavigationDestination.StaffStock
                } else {
                    PushNavigationDestination.Notifications
                }
            }

            NotificationTarget.NONE -> PushNavigationDestination.Notifications
        }
    }
}
