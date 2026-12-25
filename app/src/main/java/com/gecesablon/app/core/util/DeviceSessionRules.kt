package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.DeviceSession
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Aturan murni untuk pengurutan dan tampilan daftar sesi/perangkat masuk.
 * Menggunakan Calendar/SimpleDateFormat (tanpa java.time) agar deterministik dan kompatibel API 24+.
 */
object DeviceSessionRules {

    private val ISO_PATTERNS = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd HH:mm:ss"
    )

    /**
     * Mengurutkan daftar perangkat: perangkat saat ini selalu di paling atas,
     * lalu sisanya diurutkan dari waktu terakhir dipakai terbaru ke terlama.
     */
    fun sortSessions(sessions: List<DeviceSession>): List<DeviceSession> {
        return sessions.sortedWith(
            compareByDescending<DeviceSession> { it.isCurrent }
                .thenByDescending { parseTimestampMillis(it.lastUsedAt) ?: Long.MIN_VALUE }
                .thenBy { it.id }
        )
    }

    /**
     * Mengembalikan nama perangkat yang aman untuk ditampilkan; memakai [fallback] bila kosong.
     */
    fun resolveDeviceDisplayName(deviceName: String?, fallback: String): String {
        val cleaned = deviceName?.trim().orEmpty()
        return cleaned.ifEmpty { fallback }
    }

    /**
     * Mengubah timestamp ISO-8601 / SQL dari server menjadi teks tanggal-waktu lokal.
     * Mengembalikan null bila kosong atau gagal di-parse.
     */
    fun formatLastUsed(
        rawTimestamp: String?,
        locale: Locale,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String? {
        val millis = parseTimestampMillis(rawTimestamp) ?: return null
        val cal = Calendar.getInstance(timeZone, locale).apply {
            timeInMillis = millis
        }
        val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", locale).apply {
            this.timeZone = timeZone
        }
        return outputFormat.format(cal.time)
    }

    /**
     * Menghitung jumlah sesi perangkat lain (selain perangkat saat ini).
     */
    fun countOtherSessions(sessions: List<DeviceSession>): Int {
        return sessions.count { !it.isCurrent }
    }

    internal fun parseTimestampMillis(raw: String?): Long? {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null

        for (pattern in ISO_PATTERNS) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = parser.parse(value)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // Coba pola berikutnya
            }
        }
        return null
    }
}
