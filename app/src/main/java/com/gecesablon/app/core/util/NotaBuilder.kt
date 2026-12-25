package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.Order
import com.gecesablon.app.data.model.WorkshopContact
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Representasi satu baris item pada Nota Pesanan.
 */
data class NotaItemRow(
    val nomor: Int,
    val namaProduk: String,
    val bahan: String,
    val warna: String,
    val ukuran: String,
    val ukuranSablon: String,
    val jumlah: Int,
    val hargaSatuanFormatted: String,
    val subtotalFormatted: String
)

/**
 * Model dokumen Nota Pesanan yang siap ditulis ke PDF.
 * Bahasa dokumen selalu bahasa Indonesia.
 */
data class NotaDocument(
    val namaWorkshop: String,
    val kontakWorkshop: String,
    val alamatWorkshop: String,
    val judul: String,
    val nomorNota: String,
    val tanggalPesanan: String,
    val tanggalCetak: String,
    val namaPelanggan: String,
    val noHpPelanggan: String,
    val pages: List<PdfPaginationCalculator.PageSlice<NotaItemRow>>,
    val totalAmount: Long,
    val totalFormatted: String,
    val catatan: String,
    val catatanKaki: String
)

/**
 * Utilitas fungsi murni untuk menyusun data Nota Pesanan (PDF).
 * Tidak bergantung pada Android SDK agar mudah diuji dengan JUnit.
 */
object NotaBuilder {

    const val TITLE = "NOTA PESANAN"
    const val FOOTER_NOTE = "Dokumen ini adalah nota pesanan, bukan bukti pembayaran."
    const val EMPTY_VALUE = "—"
    const val FIRST_PAGE_MAX_ITEMS = 12
    const val SUBSEQUENT_PAGE_MAX_ITEMS = 24

    private val localeId = Locale("id", "ID")

    /**
     * Menyusun [NotaDocument] dari [order] dan [workshopContact].
     * Total diambil langsung dari [order.total] tanpa dihitung ulang.
     */
    fun build(
        order: Order,
        workshopContact: WorkshopContact,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): NotaDocument {
        val itemRows = order.items.mapIndexed { index, item ->
            val subtotal = item.hargaSatuan * item.jumlah
            NotaItemRow(
                nomor = index + 1,
                namaProduk = fallback(item.namaProduk),
                bahan = fallback(item.bahanNama),
                warna = fallback(item.warnaNama),
                ukuran = fallback(item.ukuranLabel),
                ukuranSablon = fallback(item.ukuranSablon),
                jumlah = item.jumlah,
                hargaSatuanFormatted = Formatter.formatRupiah(item.hargaSatuan, localeId),
                subtotalFormatted = Formatter.formatRupiah(subtotal, localeId)
            )
        }

        val pages = PdfPaginationCalculator.paginateItems(
            items = itemRows,
            firstPageMaxRows = FIRST_PAGE_MAX_ITEMS,
            subsequentPageMaxRows = SUBSEQUENT_PAGE_MAX_ITEMS
        )

        return NotaDocument(
            namaWorkshop = fallback(workshopContact.namaWorkshop),
            kontakWorkshop = fallback(workshopContact.noWhatsapp),
            alamatWorkshop = fallback(workshopContact.alamat),
            judul = TITLE,
            nomorNota = fallback(order.kode),
            tanggalPesanan = formatTanggal(order.dibuatPada, timeZone),
            tanggalCetak = formatTanggal(nowMillis, timeZone),
            namaPelanggan = fallback(order.namaPelanggan),
            noHpPelanggan = fallback(order.noHpPelanggan),
            pages = pages,
            totalAmount = order.total,
            totalFormatted = Formatter.formatRupiah(order.total, localeId),
            catatan = fallback(order.catatan),
            catatanKaki = FOOTER_NOTE
        )
    }

    private fun fallback(value: String?): String {
        val trimmed = value?.trim()
        return if (trimmed.isNullOrEmpty()) EMPTY_VALUE else trimmed
    }

    private fun formatTanggal(timestampMillis: Long, timeZone: TimeZone): String {
        if (timestampMillis <= 0L) return EMPTY_VALUE
        val calendar = Calendar.getInstance(timeZone, localeId).apply {
            timeInMillis = timestampMillis
        }
        val sdf = SimpleDateFormat("d MMMM yyyy, HH.mm", localeId).apply {
            this.timeZone = timeZone
        }
        return sdf.format(calendar.time)
    }
}
