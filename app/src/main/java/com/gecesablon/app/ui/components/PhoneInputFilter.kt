package com.gecesablon.app.ui.components

/**
 * Filter ketikan/tempelan bersama untuk kolom nomor HP/WhatsApp.
 * Hanya menerima angka (0-9), '+', spasi, tanda hubung (-), dan kurung '('/')',
 * dengan batas maksimal 20 karakter. Validasi akhir tetap dilakukan lewat PhoneRules.
 */
object PhoneInputFilter {
    const val MAX_LENGTH = 20

    private val ALLOWED_CHARS = setOf('+', ' ', '-', '(', ')')

    fun filter(raw: String): String {
        val filtered = buildString(raw.length.coerceAtMost(MAX_LENGTH)) {
            for (ch in raw) {
                if (ch.isDigit() || ch in ALLOWED_CHARS) {
                    append(ch)
                    if (length >= MAX_LENGTH) break
                }
            }
        }
        return filtered
    }
}
