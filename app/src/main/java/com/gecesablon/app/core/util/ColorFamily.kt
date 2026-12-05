package com.gecesablon.app.core.util

import kotlin.math.abs

/**
 * Pengelompokan warna berbasis HSL murni untuk menata tampilan pemilih warna.
 * Tidak disimpan di data.
 */
enum class ColorFamily {
    MERAH,
    PINK,
    ORANYE,
    KUNING,
    HIJAU,
    BIRU,
    UNGU,
    COKELAT,
    NETRAL;

    companion object {
        fun of(hex: String): ColorFamily {
            val clean = hex.trim().removePrefix("#")
            if (clean.length != 6) return NETRAL
            val r = clean.substring(0, 2).toIntOrNull(16)?.div(255.0) ?: return NETRAL
            val g = clean.substring(2, 4).toIntOrNull(16)?.div(255.0) ?: return NETRAL
            val b = clean.substring(4, 6).toIntOrNull(16)?.div(255.0) ?: return NETRAL

            val max = maxOf(r, g, b)
            val min = minOf(r, g, b)
            val d = max - min
            val l = (max + min) / 2.0
            val s = if (d == 0.0) 0.0 else d / (1.0 - abs(2.0 * l - 1.0))

            if (s < 0.12 || l <= 0.08 || l >= 0.94) {
                return NETRAL
            }

            var h = when (max) {
                r -> ((g - b) / d) % 6.0
                g -> ((b - r) / d) + 2.0
                else -> ((r - g) / d) + 4.0
            } * 60.0
            if (h < 0.0) h += 360.0

            return when {
                h in 10.0..45.0 && l < 0.42 -> COKELAT
                (h >= 320.0 || h < 15.0) && l >= 0.62 -> PINK
                h >= 345.0 || h < 15.0 -> MERAH
                h < 45.0 -> ORANYE
                h < 70.0 -> KUNING
                h < 165.0 -> HIJAU
                h < 255.0 -> BIRU
                h < 320.0 -> UNGU
                else -> PINK
            }
        }
    }
}
