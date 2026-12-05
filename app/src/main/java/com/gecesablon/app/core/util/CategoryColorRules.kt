package com.gecesablon.app.core.util

/**
 * Aturan murni validasi warna kategori (CategoryColor).
 */
object CategoryColorRules {

    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 40
    private val HEX_REGEX = Regex("^[0-9A-Fa-f]{6}$")

    fun normalizeHex(hex: String): String? {
        val clean = hex.trim().removePrefix("#")
        if (!HEX_REGEX.matches(clean)) return null
        return "#${clean.uppercase()}"
    }

    fun isValidName(name: String): Boolean {
        val len = name.trim().length
        return len in MIN_NAME_LENGTH..MAX_NAME_LENGTH
    }

    fun isUniqueName(name: String, existingNames: Collection<String>): Boolean {
        val normalized = name.trim().lowercase()
        return existingNames.none { it.trim().lowercase() == normalized }
    }
}
