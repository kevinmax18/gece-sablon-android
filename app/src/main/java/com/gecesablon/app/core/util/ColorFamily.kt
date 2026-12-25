package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.ProductColor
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
        /**
         * Menghitung lightness HSL (0.0 = hitam, 1.0 = putih) dari kode hex #RRGGBB.
         * Mengembalikan nilai default 0.5 jika kode hex tidak valid.
         */
        fun lightnessOf(hex: String): Double {
            val clean = hex.trim().removePrefix("#")
            if (clean.length != 6) return 0.5
            val r = clean.substring(0, 2).toIntOrNull(16)?.div(255.0) ?: return 0.5
            val g = clean.substring(2, 4).toIntOrNull(16)?.div(255.0) ?: return 0.5
            val b = clean.substring(4, 6).toIntOrNull(16)?.div(255.0) ?: return 0.5
            val max = maxOf(r, g, b)
            val min = minOf(r, g, b)
            return (max + min) / 2.0
        }

        /**
         * Mengelompokkan daftar warna berdasarkan keluarga warna (ColorFamily)
         * dan mengurutkan tiap keluarga dari terang ke gelap (lightness menurun),
         * dengan tie-breaker nama warna.
         */
        fun groupAndSortLightToDark(colors: List<ProductColor>): List<Pair<ColorFamily, List<ProductColor>>> {
            val byFamily = colors.groupBy { of(it.hex) }
            return entries.mapNotNull { family ->
                val items = byFamily[family]
                if (items.isNullOrEmpty()) {
                    null
                } else {
                    val sorted = items.sortedWith(
                        compareByDescending<ProductColor> { lightnessOf(it.hex) }
                            .thenBy { it.nama.lowercase() }
                    )
                    family to sorted
                }
            }
        }

        /**
         * Memeriksa apakah dua ProductColor merujuk ke warna yang sama
         * (berdasarkan ID jika keduanya tidak kosong, atau kombinasi nama + hex).
         */
        fun isSameColor(a: ProductColor?, b: ProductColor?): Boolean {
            if (a == null || b == null) return false
            if (a.id.isNotBlank() && b.id.isNotBlank()) return a.id == b.id
            return a.nama.equals(b.nama, ignoreCase = true) && a.hex.equals(b.hex, ignoreCase = true)
        }

        /**
         * Menyaring daftar warna berdasarkan kata kunci nama warna.
         * Saat bahasa Inggris aktif, pencarian juga mencocokkan nama terjemahan.
         */
        fun filterByQuery(
            colors: List<ProductColor>,
            query: String,
            isEnglish: Boolean = false
        ): List<ProductColor> {
            val clean = query.trim()
            if (clean.isEmpty()) return colors
            return colors.filter { color ->
                color.nama.contains(clean, ignoreCase = true) ||
                    (isEnglish && ColorNameLocalizer.localize(color.nama, true).contains(clean, ignoreCase = true))
            }
        }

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
