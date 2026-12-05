package com.gecesablon.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gecesablon.app.R
import com.gecesablon.app.core.util.SizeRules
import com.gecesablon.app.data.model.ProductSize
import com.gecesablon.app.ui.theme.ShapeCard

/**
 * Tabel panduan ukuran bersama (dipakai di Detail Produk dan bottom sheet Form Pesanan).
 * Hanya menampilkan kolom yang terisi pada minimal satu ukuran, diurutkan menurut SizeRules.
 */
@Composable
fun SizeGuideTable(
    sizes: List<ProductSize>,
    catatanUkuran: String?,
    modifier: Modifier = Modifier,
    showTitle: Boolean = true
) {
    val sorted = remember(sizes) {
        sizes.sortedBy { SizeRules.sortOrder(it.label) }
    }

    val hasLebarBadan = sorted.any { it.lebarBadan != null }
    val hasPanjangBadan = sorted.any { it.panjangBadan != null }
    val hasLenganPendek = sorted.any { it.lenganPendek != null }
    val hasLenganPanjang = sorted.any { it.lenganPanjang != null }
    val hasLebarBawah = sorted.any { it.lebarBawah != null }
    val hasAnyMeasurement = hasLebarBadan || hasPanjangBadan || hasLenganPendek || hasLenganPanjang || hasLebarBawah

    Column(modifier = modifier.fillMaxWidth()) {
        if (showTitle) {
            Text(
                text = stringResource(R.string.size_guide_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (sorted.isEmpty() || !hasAnyMeasurement) {
            Text(
                text = stringResource(R.string.size_guide_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val unit = stringResource(R.string.size_guide_unit_cm)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = ShapeCard,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    // Header
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableHeaderCell(stringResource(R.string.size_guide_col_size), widthDp = 64)
                        if (hasLebarBadan) TableHeaderCell(stringResource(R.string.size_guide_col_lebar_badan))
                        if (hasPanjangBadan) TableHeaderCell(stringResource(R.string.size_guide_col_panjang_badan))
                        if (hasLenganPendek) TableHeaderCell(stringResource(R.string.size_guide_col_lengan_pendek))
                        if (hasLenganPanjang) TableHeaderCell(stringResource(R.string.size_guide_col_lengan_panjang))
                        if (hasLebarBawah) TableHeaderCell(stringResource(R.string.size_guide_col_lebar_bawah))
                    }

                    sorted.forEachIndexed { index, size ->
                        if (index > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        }
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableValueCell(size.label, widthDp = 64, bold = true)
                            if (hasLebarBadan) TableValueCell(size.lebarBadan?.let { "$it $unit" } ?: "-")
                            if (hasPanjangBadan) TableValueCell(size.panjangBadan?.let { "$it $unit" } ?: "-")
                            if (hasLenganPendek) TableValueCell(size.lenganPendek?.let { "$it $unit" } ?: "-")
                            if (hasLenganPanjang) TableValueCell(size.lenganPanjang?.let { "$it $unit" } ?: "-")
                            if (hasLebarBawah) TableValueCell(size.lebarBawah?.let { "$it $unit" } ?: "-")
                        }
                    }
                }
            }
        }

        if (!catatanUkuran.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = catatanUkuran,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TableHeaderCell(
    text: String,
    widthDp: Int = 88
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .width(widthDp.dp)
            .padding(horizontal = 4.dp)
    )
}

@Composable
private fun TableValueCell(
    text: String,
    widthDp: Int = 88,
    bold: Boolean = false
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        ),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .width(widthDp.dp)
            .padding(horizontal = 4.dp)
    )
}
