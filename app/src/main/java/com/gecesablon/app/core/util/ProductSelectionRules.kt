package com.gecesablon.app.core.util

/**
 * Aturan murni validasi pilihan warna dan ukuran produk terhadap kategorinya.
 */
object ProductSelectionRules {

    sealed class ValidationResult {
        data object Valid : ValidationResult()
        data object EmptyColors : ValidationResult()
        data object EmptySizes : ValidationResult()
        data object ColorNotInCategory : ValidationResult()
        data object SizeNotInCategory : ValidationResult()
    }

    fun validate(
        selectedColorIds: Collection<String>,
        selectedSizeIds: Collection<String>,
        categoryColorIds: Set<String>,
        categorySizeIds: Set<String>
    ): ValidationResult {
        if (selectedColorIds.isEmpty()) return ValidationResult.EmptyColors
        if (selectedSizeIds.isEmpty()) return ValidationResult.EmptySizes
        if (selectedColorIds.any { it !in categoryColorIds }) return ValidationResult.ColorNotInCategory
        if (selectedSizeIds.any { it !in categorySizeIds }) return ValidationResult.SizeNotInCategory
        return ValidationResult.Valid
    }
}
