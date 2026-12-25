package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

/**
 * DTO satu sesi/perangkat aktif dari GET /api/sessions.
 * Menggunakan JsonPrimitive untuk id agar kompatibel dengan respons int maupun string.
 */
@Serializable
data class DeviceSessionDto(
    @SerialName("id") val id: JsonPrimitive,
    @SerialName("device_name") val deviceName: String? = null,
    @SerialName("last_used_at") val lastUsedAt: String? = null,
    @SerialName("is_current") val isCurrent: Boolean = false
) {
    val idString: String get() = id.content
}

/**
 * Request DTO untuk menghapus akun pelanggan sendiri via DELETE /api/me.
 */
@Serializable
data class DeleteAccountRequestDto(
    @SerialName("password") val password: String
)
