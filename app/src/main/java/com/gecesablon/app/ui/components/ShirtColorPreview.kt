package com.gecesablon.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.gecesablon.app.R
import com.gecesablon.app.core.util.ColorNameLocalizer
import com.gecesablon.app.data.model.ProductColor
import com.gecesablon.app.ui.theme.ShapeCard

/**
 * Mengurai kode warna hex (#RRGGBB) menjadi [Color] Compose secara aman.
 * Mengembalikan [fallback] bila string kosong atau format tidak valid.
 */
fun parseHexColorSafe(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    val normalized = hex.trim().let { if (it.startsWith("#")) it else "#$it" }
    return try {
        Color(normalized.toColorInt())
    } catch (_: Exception) {
        fallback
    }
}

/**
 * Mengembalikan nama warna yang sudah dilokalisasi ke bahasa Inggris
 * hanya saat konfigurasi bahasa aplikasi adalah English ("en").
 */
@Composable
fun rememberLocalizedColorName(originalName: String): String {
    val configuration = LocalConfiguration.current
    val locale = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
        configuration.locales[0]
    } else {
        @Suppress("DEPRECATION")
        configuration.locale
    }
    return ColorNameLocalizer.localize(originalName, locale)
}

/**
 * Pratinjau siluet kaos yang digambar langsung dengan Compose Canvas (tanpa aset gambar).
 * Diwarnai sesuai [selectedColor] dengan garis tepi dari tema agar warna hitam maupun putih
 * tetap terlihat jelas pada tema terang maupun gelap.
 */
@Composable
fun ShirtColorPreview(
    selectedColor: ProductColor?,
    modifier: Modifier = Modifier
) {
    val fallbackFill = MaterialTheme.colorScheme.surfaceVariant
    val shirtFill = parseHexColorSafe(selectedColor?.hex, fallbackFill)
    // Garis tepi memakai kontras tema agar kaos hitam tetap jelas di mode gelap
    // dan kaos putih tetap jelas di mode terang.
    val outlineColor = if (shirtFill.luminance() > 0.6f) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    }
    val creaseColor = if (shirtFill.luminance() > 0.6f) {
        Color.Black.copy(alpha = 0.14f)
    } else {
        Color.White.copy(alpha = 0.18f)
    }

    val localizedName = selectedColor?.let { rememberLocalizedColorName(it.nama) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ShapeCard,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(width = 88.dp, height = 84.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    val shirtPath = Path().apply {
                        // Mulai dari sisi kiri kerah
                        moveTo(w * 0.36f, h * 0.10f)
                        // Lengkungan kerah depan (scoop)
                        quadraticTo(w * 0.50f, h * 0.24f, w * 0.64f, h * 0.10f)
                        // Bahu kanan
                        lineTo(w * 0.80f, h * 0.15f)
                        // Ujung atas lengan kanan
                        lineTo(w * 0.96f, h * 0.38f)
                        // Bawah lengan kanan
                        lineTo(w * 0.80f, h * 0.47f)
                        // Ketiak kanan
                        lineTo(w * 0.74f, h * 0.35f)
                        // Sisi kanan badan ke bawah
                        lineTo(w * 0.74f, h * 0.92f)
                        // Hem bawah kaos
                        lineTo(w * 0.26f, h * 0.92f)
                        // Sisi kiri badan ke ketiak kiri
                        lineTo(w * 0.26f, h * 0.35f)
                        // Bawah lengan kiri
                        lineTo(w * 0.20f, h * 0.47f)
                        // Ujung atas lengan kiri
                        lineTo(w * 0.04f, h * 0.38f)
                        // Bahu kiri
                        lineTo(w * 0.20f, h * 0.15f)
                        close()
                    }

                    // Isi warna kaos
                    drawPath(path = shirtPath, color = shirtFill)

                    // Garis tepi kaos
                    drawPath(
                        path = shirtPath,
                        color = outlineColor,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Detail kerah belakang (ringan)
                    val collarRib = Path().apply {
                        moveTo(w * 0.36f, h * 0.10f)
                        quadraticTo(w * 0.50f, h * 0.15f, w * 0.64f, h * 0.10f)
                    }
                    drawPath(
                        path = collarRib,
                        color = creaseColor,
                        style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Garis jahitan bawah tipis
                    drawLine(
                        color = creaseColor,
                        start = Offset(w * 0.26f, h * 0.86f),
                        end = Offset(w * 0.74f, h * 0.86f),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.shirt_color_preview_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = localizedName ?: "—",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!selectedColor?.hex.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = selectedColor?.hex.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
