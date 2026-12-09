package com.gecesablon.app.core.util

/**
 * Validasi kata sandi murni untuk aturan bisnis GeCe Screen Printing.
 * Sesuai docs/spesifikasi.md (pembaruan pasca-uji Tahap 10):
 * - Panjang 8–72 karakter.
 * - Wajib mengandung huruf kecil, huruf besar, angka, dan simbol.
 * - Tidak boleh sama dengan email akun.
 * - Pada ubah kata sandi: wajib kata sandi lama, baru tidak boleh sama dengan yang lama, dan konfirmasi cocok.
 */
object PasswordRules {

    const val MIN_LENGTH = 8
    const val MAX_LENGTH = 72

    enum class Violation {
        REQUIRED,
        TOO_SHORT,
        TOO_LONG,
        MISSING_LOWERCASE,
        MISSING_UPPERCASE,
        MISSING_DIGIT,
        MISSING_SYMBOL,
        SAME_AS_EMAIL,
        SAME_AS_OLD
    }

    data class CriteriaStatus(
        val lengthValid: Boolean = false,
        val hasLowercase: Boolean = false,
        val hasUppercase: Boolean = false,
        val hasDigit: Boolean = false,
        val hasSymbol: Boolean = false,
        val notSameAsEmail: Boolean = true,
        val notSameAsOld: Boolean = true
    ) {
        val allRequiredMet: Boolean
            get() = lengthValid &&
                hasLowercase &&
                hasUppercase &&
                hasDigit &&
                hasSymbol &&
                notSameAsEmail &&
                notSameAsOld
    }

    data class ValidationResult(
        val oldPasswordError: String? = null,
        val newPasswordError: String? = null,
        val confirmPasswordError: String? = null
    ) {
        val isValid: Boolean
            get() = oldPasswordError == null && newPasswordError == null && confirmPasswordError == null
    }

    /**
     * Mengevaluasi status pemenuhan setiap kriteria kata sandi secara langsung (untuk checklist UI & validasi).
     */
    fun evaluateCriteria(
        password: String,
        email: String? = null,
        oldPassword: String? = null
    ): CriteriaStatus {
        val normalizedEmail = email?.trim().orEmpty()
        val trimmedPassword = password.trim()
        val sameAsEmail = normalizedEmail.isNotEmpty() &&
            trimmedPassword.isNotEmpty() &&
            trimmedPassword.equals(normalizedEmail, ignoreCase = true)
        val sameAsOld = !oldPassword.isNullOrBlank() &&
            password.isNotEmpty() &&
            password == oldPassword

        return CriteriaStatus(
            lengthValid = password.length in MIN_LENGTH..MAX_LENGTH,
            hasLowercase = password.any { it.isLowerCase() },
            hasUppercase = password.any { it.isUpperCase() },
            hasDigit = password.any { it.isDigit() },
            hasSymbol = password.any { !it.isLetterOrDigit() && !it.isWhitespace() },
            notSameAsEmail = !sameAsEmail && password.isNotEmpty(),
            notSameAsOld = !sameAsOld && password.isNotEmpty()
        )
    }

    /**
     * Mengembalikan pelanggaran aturan kata sandi pertama yang ditemukan, atau null jika memenuhi semua aturan.
     */
    fun findFirstViolation(
        password: String,
        email: String? = null,
        oldPassword: String? = null
    ): Violation? {
        if (password.isBlank()) return Violation.REQUIRED
        if (password.length < MIN_LENGTH) return Violation.TOO_SHORT
        if (password.length > MAX_LENGTH) return Violation.TOO_LONG
        if (!password.any { it.isLowerCase() }) return Violation.MISSING_LOWERCASE
        if (!password.any { it.isUpperCase() }) return Violation.MISSING_UPPERCASE
        if (!password.any { it.isDigit() }) return Violation.MISSING_DIGIT
        if (!password.any { !it.isLetterOrDigit() && !it.isWhitespace() }) return Violation.MISSING_SYMBOL

        val normalizedEmail = email?.trim().orEmpty()
        if (normalizedEmail.isNotEmpty() && password.trim().equals(normalizedEmail, ignoreCase = true)) {
            return Violation.SAME_AS_EMAIL
        }

        if (!oldPassword.isNullOrBlank() && password == oldPassword) {
            return Violation.SAME_AS_OLD
        }

        return null
    }

    /**
     * Memvalidasi kata sandi baru secara murni (mengembalikan pesan bahasa Indonesia atau null).
     */
    fun validasiPassword(password: String, email: String? = null): String? {
        return when (findFirstViolation(password = password, email = email)) {
            null -> null
            Violation.REQUIRED -> "Kata sandi wajib diisi."
            Violation.TOO_SHORT -> "Kata sandi minimal 8 karakter."
            Violation.TOO_LONG -> "Kata sandi maksimal 72 karakter."
            Violation.MISSING_LOWERCASE -> "Kata sandi harus mengandung huruf kecil."
            Violation.MISSING_UPPERCASE -> "Kata sandi harus mengandung huruf besar."
            Violation.MISSING_DIGIT -> "Kata sandi harus mengandung angka."
            Violation.MISSING_SYMBOL -> "Kata sandi harus mengandung simbol."
            Violation.SAME_AS_EMAIL -> "Kata sandi tidak boleh sama dengan email."
            Violation.SAME_AS_OLD -> "Kata sandi baru tidak boleh sama dengan kata sandi lama."
        }
    }

    /**
     * Memvalidasi form ubah kata sandi baru.
     * @param lama Kata sandi lama yang dimasukkan pengguna
     * @param baru Kata sandi baru yang diinginkan
     * @param konfirmasi Konfirmasi pengulangan kata sandi baru
     * @param email Email akun (opsional) untuk memastikan kata sandi baru tidak sama dengan email
     * @return [ValidationResult] berisi pesan error per kolom (atau null jika valid)
     */
    fun validasiBaru(
        lama: String,
        baru: String,
        konfirmasi: String,
        email: String? = null
    ): ValidationResult {
        val oldError = if (lama.isBlank()) {
            "Kata sandi lama wajib diisi."
        } else {
            null
        }

        val newError = when (findFirstViolation(password = baru, email = email, oldPassword = lama)) {
            null -> null
            Violation.REQUIRED -> "Kata sandi baru wajib diisi."
            Violation.TOO_SHORT -> "Kata sandi baru minimal 8 karakter."
            Violation.TOO_LONG -> "Kata sandi baru maksimal 72 karakter."
            Violation.MISSING_LOWERCASE -> "Kata sandi baru harus mengandung huruf kecil."
            Violation.MISSING_UPPERCASE -> "Kata sandi baru harus mengandung huruf besar."
            Violation.MISSING_DIGIT -> "Kata sandi baru harus mengandung angka."
            Violation.MISSING_SYMBOL -> "Kata sandi baru harus mengandung simbol."
            Violation.SAME_AS_EMAIL -> "Kata sandi baru tidak boleh sama dengan email."
            Violation.SAME_AS_OLD -> "Kata sandi baru tidak boleh sama dengan kata sandi lama."
        }

        val confirmError = when {
            konfirmasi.isBlank() -> "Konfirmasi kata sandi wajib diisi."
            konfirmasi != baru -> "Konfirmasi kata sandi tidak cocok."
            else -> null
        }

        return ValidationResult(
            oldPasswordError = oldError,
            newPasswordError = newError,
            confirmPasswordError = confirmError
        )
    }
}
