package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO respons ukuran sablon dari Laravel API (GET /api/print-sizes dan /api/owner/print-sizes).
 */
@Serializable
data class PrintSizeDto(
    @SerialName("id")
    @Serializable(with = LenientStringIdSerializer::class)
    val id: String = "",
    @SerialName("nama")
    val nama: String = "",
    @SerialName("keterangan")
    val keterangan: String? = null,
    @SerialName("urutan")
    val urutan: Int = 0,
    @SerialName("aktif")
    @Serializable(with = FlexibleBooleanSerializer::class)
    val aktif: Boolean = true
)

/**
 * DTO request tambah/ubah ukuran sablon (POST/PUT /api/owner/print-sizes).
 */
@Serializable
data class PrintSizeRequestDto(
    @SerialName("nama")
    val nama: String,
    @SerialName("keterangan")
    val keterangan: String? = null,
    // Tanpa nilai bawaan agar field "aktif" selalu ikut terserialisasi
    // saat ApiClient.json memakai encodeDefaults = false (fix reaktivasi).
    @SerialName("aktif")
    val aktif: Boolean
)

/**
 * DTO request ubah urutan ukuran sablon (PUT /api/owner/print-sizes/reorder).
 */
@Serializable
data class ReorderPrintSizesRequestDto(
    @SerialName("ids")
    val ids: List<String>
)
