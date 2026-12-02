package com.gecesablon.app.core.util

/**
 * Hasil validasi berkas gambar sebelum diunggah ke server.
 */
enum class ImageValidationError {
    INVALID_TYPE,
    FILE_TOO_LARGE,
    EMPTY_FILE
}

/**
 * Fungsi murni untuk validasi tipe dan ukuran berkas gambar (JPG/PNG/WEBP, maks 10 MB).
 * Tanpa dependensi Android agar mudah diuji dengan JUnit.
 */
object ImageUploadRules {

    const val MAX_FILE_SIZE_BYTES = 10L * 1024L * 1024L

    val ALLOWED_MIME_TYPES = setOf(
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp"
    )

    fun validate(mimeType: String?, sizeBytes: Long?): ImageValidationError? {
        if (mimeType != null && mimeType.trim().lowercase() !in ALLOWED_MIME_TYPES) {
            return ImageValidationError.INVALID_TYPE
        }
        if (sizeBytes != null) {
            if (sizeBytes <= 0L) return ImageValidationError.EMPTY_FILE
            if (sizeBytes > MAX_FILE_SIZE_BYTES) return ImageValidationError.FILE_TOO_LARGE
        }
        return null
    }

    fun validateBytes(mimeType: String?, byteCount: Int): ImageValidationError? {
        if (mimeType != null && mimeType.trim().lowercase() !in ALLOWED_MIME_TYPES) {
            return ImageValidationError.INVALID_TYPE
        }
        if (byteCount <= 0) return ImageValidationError.EMPTY_FILE
        if (byteCount.toLong() > MAX_FILE_SIZE_BYTES) return ImageValidationError.FILE_TOO_LARGE
        return null
    }

    fun fileExtensionForMime(mimeType: String?): String {
        return when (mimeType?.trim()?.lowercase()) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
    }
}
