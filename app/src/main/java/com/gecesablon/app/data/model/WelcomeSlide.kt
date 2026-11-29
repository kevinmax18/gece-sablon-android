package com.gecesablon.app.data.model

/**
 * Model data untuk slide gambar pada halaman Welcome.
 */
data class WelcomeSlide(
    val id: String,
    val imagePath: String,
    val judul: String? = null,
    val urutan: Int,
    val aktif: Boolean = true
)
