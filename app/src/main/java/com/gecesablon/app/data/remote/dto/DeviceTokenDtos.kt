package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Request body untuk mendaftarkan token perangkat FCM ke server.
 * Token tidak pernah dicatat di log atau disimpan di DataStore.
 */
@Serializable
data class RegisterDeviceTokenRequestDto(
    val token: String,
    val platform: String = "android"
)

/**
 * Request body untuk menghapus token perangkat FCM dari server.
 * Token tidak pernah dicatat di log.
 */
@Serializable
data class DeleteDeviceTokenRequestDto(
    val token: String
)
