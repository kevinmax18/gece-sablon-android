package com.gecesablon.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO informasi kontak workshop dari Laravel API.
 */
@Serializable
data class WorkshopContactDto(
    @SerialName("nama_workshop") val namaWorkshop: String = "",
    @SerialName("no_whatsapp") val noWhatsapp: String = "",
    @SerialName("alamat") val alamat: String = "",
    @SerialName("jam_operasional") val jamOperasional: String = "",
    @SerialName("email") val email: String? = null,
    @SerialName("tautan_peta") val tautanPeta: String? = null,
    @SerialName("instagram") val instagram: String? = null
)

/**
 * Body JSON lengkap untuk PUT /api/staff/workshop-contact.
 * Tanpa nilai default agar ketujuh field selalu terkirim ke server.
 */
@Serializable
data class WorkshopContactRequestDto(
    @SerialName("nama_workshop") val namaWorkshop: String,
    @SerialName("no_whatsapp") val noWhatsapp: String,
    @SerialName("alamat") val alamat: String,
    @SerialName("jam_operasional") val jamOperasional: String,
    @SerialName("email") val email: String?,
    @SerialName("tautan_peta") val tautanPeta: String?,
    @SerialName("instagram") val instagram: String?
)
