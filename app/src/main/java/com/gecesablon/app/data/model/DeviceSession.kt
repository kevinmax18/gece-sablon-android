package com.gecesablon.app.data.model

/**
 * Representasi satu sesi/perangkat yang sedang masuk untuk akun saat ini.
 */
data class DeviceSession(
    val id: String,
    val deviceName: String,
    val lastUsedAt: String?,
    val isCurrent: Boolean
)
