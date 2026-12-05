package com.gecesablon.app.core.util

/**
 * Aturan bisnis murni untuk validasi kode OTP (One-Time Password) 6 digit pada Tahap 10.
 * Kode OTP hanya boleh berisi angka ASCII ('0'..'9') dan panjangnya tepat 6 digit.
 */
object OtpRules {

    const val OTP_LENGTH = 6

    /**
     * Menyaring input agar hanya berisi digit angka ASCII ('0'..'9') dan maksimal 6 karakter.
     */
    fun sanitize(raw: String): String {
        return raw.filter { it in '0'..'9' }.take(OTP_LENGTH)
    }

    /**
     * Mengembalikan true jika kode terdiri dari tepat 6 digit angka ASCII ('0'..'9').
     */
    fun isValid(code: String): Boolean {
        return code.length == OTP_LENGTH && code.all { it in '0'..'9' }
    }

    /**
     * Memvalidasi kode OTP dan mengembalikan pesan error jika tidak valid, atau null jika valid.
     */
    fun validate(code: String): String? {
        return when {
            code.isBlank() -> "Kode OTP wajib diisi."
            !code.all { it in '0'..'9' } -> "Kode OTP hanya boleh berisi angka."
            code.length != OTP_LENGTH -> "Kode OTP harus tepat 6 digit."
            else -> null
        }
    }
}
