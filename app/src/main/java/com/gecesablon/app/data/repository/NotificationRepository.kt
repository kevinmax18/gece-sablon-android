package com.gecesablon.app.data.repository

import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.model.NotificationFeed
import kotlinx.coroutines.flow.StateFlow

/**
 * Kontrak repository untuk notifikasi dalam aplikasi.
 */
interface NotificationRepository {
    val unreadCount: StateFlow<Int>

    suspend fun getNotifications(): Resource<NotificationFeed>

    suspend fun refreshUnreadCount(): Resource<Int>

    suspend fun markAsRead(id: String): Resource<Unit>

    suspend fun markAllAsRead(): Resource<Unit>

    fun clear()
}
