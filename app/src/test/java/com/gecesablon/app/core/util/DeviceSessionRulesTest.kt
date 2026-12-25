package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.DeviceSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale
import java.util.TimeZone

class DeviceSessionRulesTest {

    @Test
    fun sortSessions_placesCurrentFirst_thenNewestLastUsed() {
        val sessions = listOf(
            DeviceSession(id = "1", deviceName = "Pixel 7", lastUsedAt = "2026-12-20T10:00:00Z", isCurrent = false),
            DeviceSession(id = "2", deviceName = "Galaxy S24", lastUsedAt = "2026-12-24T12:00:00Z", isCurrent = false),
            DeviceSession(id = "3", deviceName = "Redmi Note 13", lastUsedAt = "2026-12-19T08:00:00Z", isCurrent = true)
        )

        val sorted = DeviceSessionRules.sortSessions(sessions)
        assertEquals(listOf("3", "2", "1"), sorted.map { it.id })
    }

    @Test
    fun resolveDeviceDisplayName_fallsBackWhenBlank() {
        assertEquals("Perangkat tidak dikenal", DeviceSessionRules.resolveDeviceDisplayName(null, "Perangkat tidak dikenal"))
        assertEquals("Perangkat tidak dikenal", DeviceSessionRules.resolveDeviceDisplayName("   ", "Perangkat tidak dikenal"))
        assertEquals("Pixel 8", DeviceSessionRules.resolveDeviceDisplayName(" Pixel 8 ", "Perangkat tidak dikenal"))
    }

    @Test
    fun formatLastUsed_formatsDeterministicallyWithGivenTimezoneAndLocale() {
        val wita = TimeZone.getTimeZone("GMT+08:00")
        val formatted = DeviceSessionRules.formatLastUsed(
            rawTimestamp = "2026-12-25T07:30:00Z",
            locale = Locale.US,
            timeZone = wita
        )
        assertEquals("25 Dec 2026, 15:30", formatted)
    }

    @Test
    fun formatLastUsed_returnsNullForBlankOrInvalid() {
        val utc = TimeZone.getTimeZone("UTC")
        assertNull(DeviceSessionRules.formatLastUsed(null, Locale.US, utc))
        assertNull(DeviceSessionRules.formatLastUsed("", Locale.US, utc))
        assertNull(DeviceSessionRules.formatLastUsed("not-a-date", Locale.US, utc))
    }

    @Test
    fun countOtherSessions_excludesCurrentDevice() {
        val sessions = listOf(
            DeviceSession(id = "1", deviceName = "A", lastUsedAt = null, isCurrent = true),
            DeviceSession(id = "2", deviceName = "B", lastUsedAt = null, isCurrent = false),
            DeviceSession(id = "3", deviceName = "C", lastUsedAt = null, isCurrent = false)
        )
        assertEquals(2, DeviceSessionRules.countOtherSessions(sessions))
        assertEquals(0, DeviceSessionRules.countOtherSessions(sessions.filter { it.isCurrent }))
    }
}
