package com.gecesablon.app.core.util

/**
 * Perhitungan murni sisa waktu tunggu (cooldown) kirim ulang OTP.
 * Menerima parameter waktu "sekarang" agar pengujian JUnit deterministik.
 */
object ResendCooldown {

    const val DEFAULT_COOLDOWN_SECONDS = 60

    /**
     * Menghitung sisa detik tunggu dari waktu [nowMillis] hingga [resendAfterEpochMillis].
     * Menggunakan pembulatan ke atas agar sisa < 1 detik tetap terbaca 1 detik hingga waktu habis.
     * Mengembalikan 0 jika waktu tunggu sudah lewat atau sama dengan [nowMillis].
     */
    fun remainingSeconds(nowMillis: Long, resendAfterEpochMillis: Long): Int {
        val diffMillis = resendAfterEpochMillis - nowMillis
        if (diffMillis <= 0L) return 0
        return ((diffMillis + 999L) / 1000L)
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
    }

    /**
     * Menghitung timestamp target (epoch milidetik) dari [nowMillis] ditambah [delaySeconds] detik.
     */
    fun targetEpochMillisFromDelay(nowMillis: Long, delaySeconds: Int): Long {
        val safeSeconds = delaySeconds.coerceAtLeast(0).toLong()
        return nowMillis + safeSeconds * 1000L
    }

    /**
     * Mengembalikan true jika pengguna sudah diperbolehkan meminta kirim ulang OTP.
     */
    fun canResend(nowMillis: Long, resendAfterEpochMillis: Long): Boolean {
        return remainingSeconds(nowMillis, resendAfterEpochMillis) == 0
    }
}
