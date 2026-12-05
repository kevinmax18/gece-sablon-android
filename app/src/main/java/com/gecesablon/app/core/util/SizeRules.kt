package com.gecesablon.app.core.util

/**
 * Aturan murni untuk validasi, pengurutan, dan kolom aktif ukuran kategori (CategorySize).
 */
object SizeRules {

    const val MIN_MEASUREMENT_CM = 10
    const val MAX_MEASUREMENT_CM = 200

    val ALLOWED_LABELS: List<String> = listOf(
        "S", "M", "L", "XL", "2XL", "3XL", "4XL", "5XL", "XXL", "XXXL"
    )

    private val ORDER_MAP: Map<String, Int> = mapOf(
        "S" to 0,
        "M" to 1,
        "L" to 2,
        "XL" to 3,
        "2XL" to 4,
        "XXL" to 4,
        "3XL" to 5,
        "XXXL" to 5,
        "4XL" to 6,
        "5XL" to 7
    )

    enum class MeasurementColumn {
        LEBAR_BADAN,
        PANJANG_BADAN,
        LENGAN_PENDEK,
        LENGAN_PANJANG,
        LEBAR_BAWAH
    }

    fun normalizeLabel(label: String): String = label.trim().uppercase()

    fun isValidLabel(label: String): Boolean = normalizeLabel(label) in ORDER_MAP

    fun isUniqueLabel(label: String, existingLabels: Collection<String>): Boolean {
        val normalized = normalizeLabel(label)
        return existingLabels.none { normalizeLabel(it) == normalized }
    }

    fun sortOrder(label: String): Int = ORDER_MAP[normalizeLabel(label)] ?: Int.MAX_VALUE

    fun isValidMeasurement(cm: Int): Boolean = cm in MIN_MEASUREMENT_CM..MAX_MEASUREMENT_CM

    fun isValidOptionalMeasurement(cm: Int?): Boolean = cm == null || isValidMeasurement(cm)

    /**
     * Mengembalikan daftar kolom pengukuran yang memiliki minimal satu nilai terisi.
     * Lebar Badan dan Panjang Badan selalu aktif karena wajib.
     */
    fun activeColumns(
        hasLenganPendek: Boolean,
        hasLenganPanjang: Boolean,
        hasLebarBawah: Boolean
    ): List<MeasurementColumn> = buildList {
        add(MeasurementColumn.LEBAR_BADAN)
        add(MeasurementColumn.PANJANG_BADAN)
        if (hasLenganPendek) add(MeasurementColumn.LENGAN_PENDEK)
        if (hasLenganPanjang) add(MeasurementColumn.LENGAN_PANJANG)
        if (hasLebarBawah) add(MeasurementColumn.LEBAR_BAWAH)
    }
}
