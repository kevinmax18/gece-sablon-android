package com.gecesablon.app.data.model

/**
 * Model data informasi kontak workshop GeCe Screen Printing.
 */
data class WorkshopContact(
    val namaWorkshop: String,
    val noWhatsapp: String,
    val alamat: String,
    val jamOperasional: String,
    val email: String? = null,
    val tautanPeta: String? = null,
    val instagram: String? = null
)
