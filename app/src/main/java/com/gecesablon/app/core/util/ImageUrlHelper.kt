package com.gecesablon.app.core.util

import com.gecesablon.app.BuildConfig

/**
 * Helper untuk mengubah path gambar relatif dari server (mis. "products/abc.jpg")
 * menjadi URL lengkap dengan menambahkan BASE_URL + "storage/".
 */
object ImageUrlHelper {

    fun resolveImageUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        val trimmed = path.trim()
        if (
            trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("content://", ignoreCase = true) ||
            trimmed.startsWith("file://", ignoreCase = true)
        ) {
            return trimmed
        }
        val base = if (BuildConfig.BASE_URL.endsWith("/")) {
            BuildConfig.BASE_URL
        } else {
            "${BuildConfig.BASE_URL}/"
        }
        val cleanPath = trimmed.removePrefix("/")
        return if (cleanPath.startsWith("storage/")) {
            "$base$cleanPath"
        } else {
            "${base}storage/$cleanPath"
        }
    }
}
