package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

/**
 * DTO respons daftar notifikasi dari GET /api/notifications.
 */
@Serializable
data class NotificationListResponseDto(
    val success: Boolean = true,
    val data: List<NotificationDto> = emptyList(),
    @SerialName("unread_count")
    val unreadCount: Int = 0
)

/**
 * DTO item notifikasi dari server.
 */
@Serializable
data class NotificationDto(
    val id: JsonPrimitive,
    val type: String = "",
    val data: Map<String, JsonElement>? = null,
    @SerialName("order_id")
    val orderId: JsonPrimitive? = null,
    @SerialName("read_at")
    val readAt: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)
