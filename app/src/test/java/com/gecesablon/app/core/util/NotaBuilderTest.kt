package com.gecesablon.app.core.util

import com.gecesablon.app.data.model.Order
import com.gecesablon.app.data.model.OrderItem
import com.gecesablon.app.data.model.OrderStatus
import com.gecesablon.app.data.model.WorkshopContact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class NotaBuilderTest {

    private val wibZone = TimeZone.getTimeZone("Asia/Jakarta")

    private val sampleContact = WorkshopContact(
        namaWorkshop = "GeCe Screen Printing",
        noWhatsapp = "081234567890",
        alamat = "Jl. Sablon No. 10, Bandung",
        jamOperasional = "09.00 - 17.00"
    )

    private fun fixedTimeMillis(): Long {
        val cal = Calendar.getInstance(wibZone).apply {
            set(2026, Calendar.DECEMBER, 13, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    @Test
    fun `build satu item menghasilkan satu halaman dan total sama dengan pesanan`() {
        val order = Order(
            id = "ord-1",
            kode = "GEC-20261213-001",
            namaPelanggan = "Budi Santoso",
            noHpPelanggan = "081299988877",
            status = OrderStatus.SEDANG_DIPROSES,
            total = 150000L,
            catatan = "Sablon dada kiri",
            dibuatPada = fixedTimeMillis(),
            items = listOf(
                OrderItem(
                    productId = "prod-1",
                    namaProduk = "Kaos Combed 30s",
                    bahanNama = "Cotton Combed 30s",
                    warnaNama = "Hitam",
                    ukuranLabel = "L",
                    ukuranSablon = "Sedang (A4)",
                    jumlah = 2,
                    hargaSatuan = 75000L
                )
            )
        )

        val nota = NotaBuilder.build(
            order = order,
            workshopContact = sampleContact,
            nowMillis = fixedTimeMillis(),
            timeZone = wibZone
        )

        assertEquals("NOTA PESANAN", nota.judul)
        assertEquals("GEC-20261213-001", nota.nomorNota)
        assertEquals("GeCe Screen Printing", nota.namaWorkshop)
        assertEquals("081234567890", nota.kontakWorkshop)
        assertEquals("Budi Santoso", nota.namaPelanggan)
        assertEquals("081299988877", nota.noHpPelanggan)
        assertEquals(150000L, nota.totalAmount)
        assertEquals("Rp150.000", nota.totalFormatted)
        assertEquals("Sablon dada kiri", nota.catatan)
        assertEquals("Dokumen ini adalah nota pesanan, bukan bukti pembayaran.", nota.catatanKaki)
        assertEquals(1, nota.pages.size)
        assertEquals(1, nota.pages[0].items.size)
        assertEquals("Sedang (A4)", nota.pages[0].items[0].ukuranSablon)
        assertEquals("Rp75.000", nota.pages[0].items[0].hargaSatuanFormatted)
        assertEquals("Rp150.000", nota.pages[0].items[0].subtotalFormatted)
        assertTrue(nota.tanggalPesanan.contains("13 Desember 2026"))
    }

    @Test
    fun `build banyak item membagi menjadi lebih dari satu halaman`() {
        val items = (1..15).map { idx ->
            OrderItem(
                productId = "prod-$idx",
                namaProduk = "Produk $idx",
                bahanNama = "Combed 24s",
                warnaNama = "Putih",
                ukuranLabel = "M",
                jumlah = 1,
                hargaSatuan = 50000L
            )
        }
        val order = Order(
            id = "ord-many",
            kode = "GEC-20261213-002",
            namaPelanggan = "Siti Aminah",
            noHpPelanggan = "081300011122",
            status = OrderStatus.DITERIMA,
            total = 750000L,
            dibuatPada = fixedTimeMillis(),
            items = items
        )

        val nota = NotaBuilder.build(
            order = order,
            workshopContact = sampleContact,
            nowMillis = fixedTimeMillis(),
            timeZone = wibZone
        )

        assertEquals(2, nota.pages.size)
        assertEquals(NotaBuilder.FIRST_PAGE_MAX_ITEMS, nota.pages[0].items.size)
        assertEquals(3, nota.pages[1].items.size)
        assertEquals(750000L, nota.totalAmount)
        assertEquals("Rp750.000", nota.totalFormatted)
    }

    @Test
    fun `nilai kosong tampil sebagai tanda pisah em dash`() {
        val order = Order(
            id = "ord-empty",
            kode = "GEC-20261213-003",
            namaPelanggan = "Andi",
            noHpPelanggan = null,
            status = OrderStatus.DITERIMA,
            total = 60000L,
            catatan = "   ",
            dibuatPada = fixedTimeMillis(),
            items = listOf(
                OrderItem(
                    productId = "prod-1",
                    namaProduk = "Kaos Polos",
                    bahanNama = "",
                    warnaNama = "Navy",
                    ukuranLabel = "XL",
                    ukuranSablon = null,
                    jumlah = 1,
                    hargaSatuan = 60000L
                )
            )
        )

        val nota = NotaBuilder.build(
            order = order,
            workshopContact = sampleContact,
            nowMillis = fixedTimeMillis(),
            timeZone = wibZone
        )

        assertEquals(NotaBuilder.EMPTY_VALUE, nota.noHpPelanggan)
        assertEquals(NotaBuilder.EMPTY_VALUE, nota.catatan)
        assertEquals(NotaBuilder.EMPTY_VALUE, nota.pages[0].items[0].bahan)
        assertEquals(NotaBuilder.EMPTY_VALUE, nota.pages[0].items[0].ukuranSablon)
    }
}
