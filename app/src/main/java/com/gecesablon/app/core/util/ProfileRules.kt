package com.gecesablon.app.core.util

enum class ProfileNameError {
    EMPTY,
    TOO_SHORT,
    TOO_LONG
}

enum class AvatarFileError {
    INVALID_TYPE,
    TOO_LARGE
}

/**
 * Aturan validasi murni untuk Edit Profil dan unggah foto profil.
 */
object ProfileRules {
    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 100
    const val MAX_AVATAR_BYTES = 5L * 1024L * 1024L // 5 MB

    val ALLOWED_AVATAR_MIME_TYPES = setOf(
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp"
    )

    /**
     * Memvalidasi nama pengguna (2-100 karakter setelah trim).
     */
    fun validateName(name: String): ProfileNameError? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> ProfileNameError.EMPTY
            trimmed.length < MIN_NAME_LENGTH -> ProfileNameError.TOO_SHORT
            trimmed.length > MAX_NAME_LENGTH -> ProfileNameError.TOO_LONG
            else -> null
        }
    }

    /**
     * Memvalidasi tipe MIME (jpg/png/webp) dan ukuran file (maks 5 MB).
     */
    fun validateAvatarFile(mimeType: String?, sizeBytes: Long): AvatarFileError? {
        val normalizedMime = mimeType?.trim()?.lowercase()
        if (normalizedMime == null || normalizedMime !in ALLOWED_AVATAR_MIME_TYPES) {
            return AvatarFileError.INVALID_TYPE
        }
        if (sizeBytes <= 0L || sizeBytes > MAX_AVATAR_BYTES) {
            return AvatarFileError.TOO_LARGE
        }
        return null
    }

    /**
     * Membentuk URL lengkap foto profil dari BASE_URL dan avatar_path.
     */
    fun buildAvatarUrl(baseUrl: String, avatarPath: String?): String? {
        val path = avatarPath?.trim()?.trimStart('/')
        if (path.isNullOrEmpty()) return null
        val base = baseUrl.trim().trimEnd('/')
        return if (base.isEmpty()) null else "$base/storage/$path"
    }
}
