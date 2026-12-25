package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.PrintSize

enum class PrintSizeValidationError {
    NAME_REQUIRED,
    NAME_TOO_SHORT,
    NAME_TOO_LONG,
    DESCRIPTION_TOO_LONG
}

/**
 * Fungsi murni untuk validasi dan pengurutan ukuran sablon.
 * Ukuran sablon bersifat informasi saja dan tidak boleh masuk ke [PriceCalculator].
 */
object PrintSizeRules {

    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 60
    const val MAX_DESCRIPTION_LENGTH = 160

    fun validateName(rawName: String): PrintSizeValidationError? {
        val trimmed = rawName.trim()
        return when {
            trimmed.isEmpty() -> PrintSizeValidationError.NAME_REQUIRED
            trimmed.length < MIN_NAME_LENGTH -> PrintSizeValidationError.NAME_TOO_SHORT
            trimmed.length > MAX_NAME_LENGTH -> PrintSizeValidationError.NAME_TOO_LONG
            else -> null
        }
    }

    fun validateDescription(rawDescription: String): PrintSizeValidationError? {
        return if (rawDescription.trim().length > MAX_DESCRIPTION_LENGTH) {
            PrintSizeValidationError.DESCRIPTION_TOO_LONG
        } else {
            null
        }
    }

    /**
     * Memastikan pilihan ukuran sablon terisi (wajib saat membuat pesanan).
     */
    fun isSelectionValid(printSizeId: String?): Boolean {
        return !printSizeId.isNullOrBlank()
    }

    /**
     * Mengurutkan daftar ukuran sablon berdasarkan field [PrintSize.urutan] menaik,
     * lalu nama secara alfabetis sebagai tie-breaker.
     */
    fun sortOrdered(items: List<PrintSize>): List<PrintSize> {
        return items.sortedWith(compareBy<PrintSize> { it.urutan }.thenBy { it.nama.lowercase() })
    }
}
