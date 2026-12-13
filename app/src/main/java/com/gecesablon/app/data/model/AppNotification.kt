package com.gecesablon.app.data.model

/**
 * Model domain untuk notifikasi dalam aplikasi.
 */
data class AppNotification(
    val id: String,
    val type: String,
    val data: Map<String, String>,
    val orderId: String?,
    val readAt: String?,
    val createdAt: String
) {
    val isUnread: Boolean
        get() = readAt.isNullOrBlank()
}

/**
 * Hasil daftar notifikasi beserta jumlah yang belum dibaca.
 */
data class NotificationFeed(
    val items: List<AppNotification> = emptyList(),
    val unreadCount: Int = 0
)
