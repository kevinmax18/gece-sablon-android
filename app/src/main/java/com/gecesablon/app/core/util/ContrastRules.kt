package com.gecesablon.app.core.util

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Fungsi murni untuk menghitung luminansi relatif dan rasio kontras WCAG 2.1.
 * Tidak bergantung pada tipe Android agar dapat diuji langsung dengan JUnit.
 */
object ContrastRules {

    const val MIN_CONTRAST_NORMAL_TEXT = 4.5
    const val MIN_CONTRAST_LARGE_OR_UI = 3.0

    /**
     * Menghitung luminansi relatif dari nilai warna ARGB 32-bit (mis. 0xFF171717L).
     */
    fun relativeLuminance(argb: Long): Double {
        val r = ((argb shr 16) and 0xFF) / 255.0
        val g = ((argb shr 8) and 0xFF) / 255.0
        val b = (argb and 0xFF) / 255.0
        return 0.2126 * linearize(r) + 0.7152 * linearize(g) + 0.0722 * linearize(b)
    }

    /**
     * Menghitung rasio kontras WCAG antara dua warna ARGB 32-bit.
     */
    fun contrastRatio(foregroundArgb: Long, backgroundArgb: Long): Double {
        val l1 = relativeLuminance(foregroundArgb)
        val l2 = relativeLuminance(backgroundArgb)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun linearize(channel: Double): Double {
        return if (channel <= 0.04045) {
            channel / 12.92
        } else {
            ((channel + 0.055) / 1.055).pow(2.4)
        }
    }
}
