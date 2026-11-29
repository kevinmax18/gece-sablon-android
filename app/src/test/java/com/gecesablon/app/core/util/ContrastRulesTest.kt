package com.gecesablon.app.core.util

import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastRulesTest {

    // Token Tema Terang (dari Color.kt)
    private val inkBlack = 0xFF111111L
    private val lightBg = 0xFFFAFAF7L
    private val lightSurface = 0xFFF1F1EDL
    private val lightTextMain = 0xFF171717L
    private val lightTextMuted = 0xFF737373L
    private val accentYellow = 0xFFF5E85BL
    private val lightSuccessBg = 0xFFE6F4EAL
    private val lightSuccessText = 0xFF137333L
    private val lightCancelBg = 0xFFFCE8E6L
    private val lightCancelText = 0xFFC5221FL

    // Token Tema Gelap (dari Color.kt)
    private val darkBg = 0xFF121210L
    private val darkSurface = 0xFF1D1D1AL
    private val darkTextMain = 0xFFF3F3EEL
    private val darkTextMuted = 0xFFA6A69EL
    private val darkSuccessBg = 0xFF1B3A24L
    private val darkSuccessText = 0xFF81C995L
    private val darkCancelBg = 0xFF421A18L
    private val darkCancelText = 0xFFF28B82L

    private fun assertContrastAtLeast(label: String, fg: Long, bg: Long, minRatio: Double) {
        val ratio = ContrastRules.contrastRatio(fg, bg)
        assertTrue(
            "$label contrast ratio $ratio is below $minRatio",
            ratio >= minRatio
        )
    }

    @Test
    fun lightTheme_allRolePairsMeetContrast() {
        assertContrastAtLeast("Light textMain on background", lightTextMain, lightBg, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Light textMain on surface", lightTextMain, lightSurface, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Light textMuted on background (UI/large)", lightTextMuted, lightBg, ContrastRules.MIN_CONTRAST_LARGE_OR_UI)
        assertContrastAtLeast("Light onAccent on accent", inkBlack, accentYellow, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Light primaryInk on background", inkBlack, lightBg, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Light onHighlight on highlight", lightBg, inkBlack, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Light successText on successBg", lightSuccessText, lightSuccessBg, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Light cancelText on cancelBg", lightCancelText, lightCancelBg, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
    }

    @Test
    fun darkTheme_allRolePairsMeetContrast() {
        assertContrastAtLeast("Dark textMain on background", darkTextMain, darkBg, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Dark textMain on surface", darkTextMain, darkSurface, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Dark textMuted on background", darkTextMuted, darkBg, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Dark textMuted on surface", darkTextMuted, darkSurface, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Dark onAccent on accent (WORKSHOP badge)", inkBlack, accentYellow, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Dark primaryInk on background", darkTextMain, darkBg, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Dark onHighlight on highlight", inkBlack, lightSurface, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Dark successText on successBg", darkSuccessText, darkSuccessBg, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
        assertContrastAtLeast("Dark cancelText on cancelBg", darkCancelText, darkCancelBg, ContrastRules.MIN_CONTRAST_NORMAL_TEXT)
    }
}
