package com.gecesablon.app.ui.staff.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.gecesablon.app.core.util.NotaDocument
import java.io.OutputStream

/**
 * Penulis dokumen PDF Nota Pesanan berbasis [PdfDocument] bawaan Android (ukuran A4).
 * Ditaruh di ui/staff/export agar tidak mencemari layer core/data dengan Android SDK.
 */
object NotaPdfWriter {

    private const val PAGE_WIDTH = 595 // A4 width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 height in points (72 dpi)
    private const val MARGIN_X = 40f
    private const val MARGIN_TOP = 40f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)

    fun writePdf(nota: NotaDocument, outputStream: OutputStream) {
        val pdfDocument = PdfDocument()

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(27, 28, 29)
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(27, 28, 29)
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(27, 28, 29)
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(107, 114, 128)
            textSize = 9f
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(229, 231, 235)
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(249, 250, 251)
            style = Paint.Style.FILL
        }

        try {
            val totalPages = nota.pages.size
            for (slice in nota.pages) {
                val pageInfo = PdfDocument.PageInfo.Builder(
                    PAGE_WIDTH,
                    PAGE_HEIGHT,
                    slice.pageNumber
                ).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas: Canvas = page.canvas

                var y = MARGIN_TOP

                if (slice.pageNumber == 1) {
                    // Header Workshop & Judul Nota
                    canvas.drawText(nota.namaWorkshop, MARGIN_X, y + 14f, titlePaint)
                    y += 18f
                    canvas.drawText("WhatsApp: ${nota.kontakWorkshop}", MARGIN_X, y + 10f, subtitlePaint)
                    y += 13f
                    canvas.drawText(truncateText(nota.alamatWorkshop, 85), MARGIN_X, y + 10f, subtitlePaint)
                    y += 18f

                    canvas.drawLine(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y, linePaint)
                    y += 16f

                    // Judul & Info Nota
                    canvas.drawText(nota.judul, MARGIN_X, y + 12f, titlePaint)
                    y += 20f

                    canvas.drawText("Nomor Nota", MARGIN_X, y + 10f, subtitlePaint)
                    canvas.drawText(": ${nota.nomorNota}", MARGIN_X + 95f, y + 10f, boldPaint)
                    y += 14f

                    canvas.drawText("Tanggal Pesanan", MARGIN_X, y + 10f, subtitlePaint)
                    canvas.drawText(": ${nota.tanggalPesanan}", MARGIN_X + 95f, y + 10f, textPaint)
                    y += 14f

                    canvas.drawText("Pelanggan", MARGIN_X, y + 10f, subtitlePaint)
                    canvas.drawText(": ${truncateText(nota.namaPelanggan, 45)}", MARGIN_X + 95f, y + 10f, boldPaint)
                    y += 14f

                    canvas.drawText("No. HP", MARGIN_X, y + 10f, subtitlePaint)
                    canvas.drawText(": ${nota.noHpPelanggan}", MARGIN_X + 95f, y + 10f, textPaint)
                    y += 18f
                } else {
                    canvas.drawText(
                        "${nota.judul} - ${nota.nomorNota} (Lanjutan)",
                        MARGIN_X,
                        y + 12f,
                        boldPaint
                    )
                    y += 18f
                    canvas.drawLine(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y, linePaint)
                    y += 12f
                }

                // Header Tabel Item
                val tableTop = y
                canvas.drawRect(MARGIN_X, tableTop, MARGIN_X + CONTENT_WIDTH, tableTop + 20f, boxPaint)
                canvas.drawLine(MARGIN_X, tableTop, MARGIN_X + CONTENT_WIDTH, tableTop, linePaint)
                canvas.drawLine(MARGIN_X, tableTop + 20f, MARGIN_X + CONTENT_WIDTH, tableTop + 20f, linePaint)

                val colNoX = MARGIN_X + 4f
                val colProdukX = MARGIN_X + 26f
                val colVarianX = MARGIN_X + 165f
                val colQtyX = MARGIN_X + 315f
                val colHargaX = MARGIN_X + 355f
                val colSubX = MARGIN_X + 435f

                canvas.drawText("No", colNoX, tableTop + 13f, boldPaint)
                canvas.drawText("Produk", colProdukX, tableTop + 13f, boldPaint)
                canvas.drawText("Bahan / Warna / Ukuran", colVarianX, tableTop + 13f, boldPaint)
                canvas.drawText("Jml", colQtyX, tableTop + 13f, boldPaint)
                canvas.drawText("Harga", colHargaX, tableTop + 13f, boldPaint)
                canvas.drawText("Subtotal", colSubX, tableTop + 13f, boldPaint)

                y = tableTop + 20f

                val rowHeight = 30f
                for (item in slice.items) {
                    val textY = y + 12f
                    val varianText = "${item.bahan} / ${item.warna} / ${item.ukuran}"
                    canvas.drawText(item.nomor.toString(), colNoX, textY, textPaint)
                    canvas.drawText(truncateText(item.namaProduk, 24), colProdukX, textY, textPaint)
                    canvas.drawText(truncateText(varianText, 26), colVarianX, textY, textPaint)
                    canvas.drawText(
                        truncateText("Sablon: ${item.ukuranSablon}", 26),
                        colVarianX,
                        textY + 11f,
                        subtitlePaint
                    )
                    canvas.drawText(item.jumlah.toString(), colQtyX, textY, textPaint)
                    canvas.drawText(item.hargaSatuanFormatted, colHargaX, textY, textPaint)
                    canvas.drawText(item.subtotalFormatted, colSubX, textY, boldPaint)

                    y += rowHeight
                    canvas.drawLine(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y, linePaint)
                }

                // Ringkasan Total & Catatan pada halaman terakhir
                if (slice.pageNumber == totalPages) {
                    y += 14f
                    canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 26f, boxPaint)
                    canvas.drawText("TOTAL PESANAN", MARGIN_X + 8f, y + 17f, boldPaint)
                    canvas.drawText(nota.totalFormatted, colSubX, y + 17f, titlePaint.apply { textSize = 12f })
                    y += 38f

                    canvas.drawText("Catatan Pesanan:", MARGIN_X, y + 10f, boldPaint)
                    y += 14f
                    canvas.drawText(truncateText(nota.catatan, 90), MARGIN_X, y + 10f, textPaint)
                    y += 24f

                    canvas.drawLine(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y, linePaint)
                    y += 14f
                    canvas.drawText(nota.catatanKaki, MARGIN_X, y + 10f, subtitlePaint)
                }

                // Footer nomor halaman
                val pageFooter = "Halaman ${slice.pageNumber} dari $totalPages • Dicetak ${nota.tanggalCetak}"
                canvas.drawText(pageFooter, MARGIN_X, PAGE_HEIGHT - 24f, subtitlePaint)

                pdfDocument.finishPage(page)
            }

            pdfDocument.writeTo(outputStream)
        } finally {
            pdfDocument.close()
        }
    }

    private fun truncateText(text: String, maxLen: Int): String {
        return if (text.length <= maxLen) text else text.take(maxLen - 1) + "…"
    }
}
