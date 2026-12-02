package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO slide halaman Welcome dari Laravel API.
 */
@Serializable
data class WelcomeSlideDto(
    @Serializable(with = LenientStringIdSerializer::class)
    @SerialName("id") val id: String,
    @SerialName("image_path") val imagePath: String = "",
    @SerialName("judul") val judul: String? = null,
    @SerialName("urutan") val urutan: Int = 0,
    @Serializable(with = LenientBooleanSerializer::class)
    @SerialName("aktif") val aktif: Boolean = true
)

/**
 * Body JSON untuk PUT /api/staff/welcome-slides/{id}.
 */
@Serializable
data class UpdateWelcomeSlideRequestDto(
    @SerialName("judul") val judul: String?,
    @SerialName("aktif") val aktif: Boolean
)

/**
 * Body JSON untuk PUT /api/staff/welcome-slides/reorder.
 */
@Serializable
data class ReorderWelcomeSlidesRequestDto(
    @SerialName("slide_ids") val slideIds: List<String>
)
