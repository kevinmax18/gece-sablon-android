package com.gecesablon.app.core.util

/**
 * Aturan validasi file gambar (jpg/png/webp, maksimal 10 MB) untuk produk dan slide welcome.
 */
object ImageValidationRules {
    const val MAX_IMAGE_BYTES = 10L * 1024L * 1024L
    val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")

    fun isValidMimeType(mimeType: String?): Boolean {
        if (mimeType.isNullOrBlank()) return false
        return mimeType.trim().lowercase() in ALLOWED_MIME_TYPES
    }

    fun isValidSize(sizeBytes: Long?): Boolean {
        if (sizeBytes == null) return true
        return sizeBytes in 1..MAX_IMAGE_BYTES
    }

    fun validate(mimeType: String?, sizeBytes: Long?): String? {
        if (mimeType != null && !isValidMimeType(mimeType)) {
            return "Format gambar harus JPG, PNG, atau WEBP."
        }
        if (sizeBytes != null && !isValidSize(sizeBytes)) {
            return "Ukuran gambar maksimal 10 MB."
        }
        return null
    }
}
