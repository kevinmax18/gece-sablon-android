package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.AppNotification

/**
 * Jenis notifikasi yang dipetakan untuk pembentukan judul dan isi di UI.
 */
enum class NotificationTextKind {
    ORDER_STATUS,
    ORDER_CANCELLED,
    ORDER_NEW,
    STOCK_LOW,
    UNKNOWN
}

/**
 * Tujuan navigasi saat notifikasi diketuk.
 */
enum class NotificationTarget {
    ORDER_DETAIL,
    STOCK_LIST,
    NONE
}

/**
 * Hasil pemetaan murni dari [AppNotification] ke data tampilan dan tujuan navigasi.
 */
data class NotificationMappedContent(
    val kind: NotificationTextKind,
    val orderCode: String = "",
    val statusCode: String = "",
    val itemName: String = "",
    val stockQuantity: String = "",
    val target: NotificationTarget = NotificationTarget.NONE,
    val orderId: String? = null
)

/**
 * Pemeta murni tipe dan data notifikasi tanpa ketergantungan Android.
 */
object NotificationMapper {

    fun map(notification: AppNotification): NotificationMappedContent {
        val normalizedType = notification.type.trim().uppercase()
        val orderId = notification.orderId?.takeIf { it.isNotBlank() }
        val orderTarget = if (orderId != null) NotificationTarget.ORDER_DETAIL else NotificationTarget.NONE

        return when (normalizedType) {
            "ORDER_STATUS" -> NotificationMappedContent(
                kind = NotificationTextKind.ORDER_STATUS,
                orderCode = notification.data["order_code"].orEmpty(),
                statusCode = notification.data["status"].orEmpty(),
                target = orderTarget,
                orderId = orderId
            )

            "ORDER_CANCELLED" -> NotificationMappedContent(
                kind = NotificationTextKind.ORDER_CANCELLED,
                orderCode = notification.data["order_code"].orEmpty(),
                target = orderTarget,
                orderId = orderId
            )

            "ORDER_NEW" -> NotificationMappedContent(
                kind = NotificationTextKind.ORDER_NEW,
                orderCode = notification.data["order_code"].orEmpty(),
                target = orderTarget,
                orderId = orderId
            )

            "STOCK_LOW" -> NotificationMappedContent(
                kind = NotificationTextKind.STOCK_LOW,
                itemName = notification.data["item_name"].orEmpty(),
                stockQuantity = notification.data["jumlah"].orEmpty(),
                target = NotificationTarget.STOCK_LIST,
                orderId = null
            )

            else -> NotificationMappedContent(
                kind = NotificationTextKind.UNKNOWN,
                target = orderTarget,
                orderId = orderId
            )
        }
    }
}
