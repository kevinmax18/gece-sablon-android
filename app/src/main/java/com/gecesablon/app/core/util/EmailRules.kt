package com.gecesablon.app.core.util

/**
 * Validasi format email murni untuk layar autentikasi.
 */
object EmailRules {

    fun isValidFormat(email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.isBlank()) return false
        val atIndex = trimmed.indexOf('@')
        if (atIndex < 1) return false
        val domain = trimmed.substring(atIndex + 1)
        if (domain.startsWith('.') || domain.endsWith('.')) return false
        return domain.contains('.') && domain.length >= 3 && !trimmed.contains(' ')
    }
}
