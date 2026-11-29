package com.gecesablon.app.core.util

/**
 * Aturan bisnis murni untuk slide halaman Welcome.
 */
object WelcomeSlideRules {
    const val MAX_ACTIVE_SLIDES = 6
    const val MAX_TITLE_LENGTH = 60

    fun canActivateMore(currentActiveCount: Int): Boolean {
        return currentActiveCount < MAX_ACTIVE_SLIDES
    }

    fun isValidTitle(title: String?): Boolean {
        if (title == null) return true
        return title.trim().length <= MAX_TITLE_LENGTH
    }
}
