package com.gecesablon.app.core.util

import kotlin.math.abs

/**
 * Konstanta rasio gambar dan validasi penyimpangan rasio untuk slide welcome dan gambar produk.
 */
object ImageRatioRules {
    const val WELCOME_SLIDE_ASPECT_RATIO = 16f / 9f
    const val PRODUCT_IMAGE_ASPECT_RATIO = 4f / 3f
    const val WELCOME_DEVIATION_THRESHOLD = 0.15f

    /**
     * Mengembalikan true jika rasio gambar (width / height) menyimpang lebih dari 15%
     * dari rasio 16:9.
     */
    fun isWelcomeRatioDeviating(width: Int, height: Int): Boolean {
        if (width <= 0 || height <= 0) return false
        val actualRatio = width.toFloat() / height.toFloat()
        val deviation = abs(actualRatio - WELCOME_SLIDE_ASPECT_RATIO) / WELCOME_SLIDE_ASPECT_RATIO
        return deviation > WELCOME_DEVIATION_THRESHOLD
    }
}
