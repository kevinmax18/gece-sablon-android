package com.gecesablon.app.core.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Penanda sumber data yang dapat menjadi kedaluwarsa setelah terjadi mutasi (tambah/ubah/hapus).
 */
enum class DataSourceKey {
    PRODUCTS,
    CATEGORIES,
    ORDERS,
    STOCK,
    FINANCE,
    ADMINS,
    WORKSHOP_CONTACT,
    WELCOME_SLIDES,
    PROFILE,
    PRINT_SIZES
}

/**
 * Mekanisme terpusat untuk menandai data kedaluwarsa per sumber data agar layar lain yang
 * kembali aktif (ON_RESUME) memuat ulang dari server secara otomatis tanpa reload berulang.
 */
class DataRefreshManager {

    private val _versions = MutableStateFlow(
        DataSourceKey.entries.associateWith { 0L }
    )
    val versions: StateFlow<Map<DataSourceKey, Long>> = _versions.asStateFlow()

    fun markStale(vararg keys: DataSourceKey) {
        if (keys.isEmpty()) return
        _versions.update { current ->
            val next = current.toMutableMap()
            keys.forEach { key ->
                next[key] = (next[key] ?: 0L) + 1L
            }
            next
        }
    }

    fun versionOf(key: DataSourceKey): Long = _versions.value[key] ?: 0L
}
