package com.gecesablon.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gecesablon.app.R
import com.gecesablon.app.core.util.ColorFamily
import com.gecesablon.app.data.model.ProductColor
import com.gecesablon.app.ui.theme.ShapeCard
import com.gecesablon.app.ui.theme.ShapeControl

/**
 * Pemilih warna bersama (dipakai di Detail Produk dan Form Pesanan).
 * Mengelompokkan warna berdasarkan ColorFamily (diurutkan dari terang ke gelap),
 * menampilkan nama terlokalisasi saat bahasa Inggris aktif + kode hex,
 * dan memberi garis tepi dari tema agar warna terang tetap jelas di tema terang/gelap.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorFamilyPicker(
    colors: List<ProductColor>,
    selectedColor: ProductColor?,
    onColorSelected: (ProductColor) -> Unit,
    modifier: Modifier = Modifier,
    onViewAllColors: (() -> Unit)? = null
) {
    val grouped = remember(colors) {
        ColorFamily.groupAndSortLightToDark(colors)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        selectedColor?.let { active ->
            val localizedActiveName = rememberLocalizedColorName(active.nama)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = ShapeCard,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val fallbackSwatch = MaterialTheme.colorScheme.outline
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(parseHexColorSafe(active.hex, fallbackSwatch))
                            .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.color_selected_label, localizedActiveName, active.hex),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        grouped.forEach { (family, familyColors) ->
            Text(
                text = stringResource(colorFamilyTitleRes(family)),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                familyColors.forEach { colorItem ->
                    val isSelected = ColorFamily.isSameColor(selectedColor, colorItem)
                    val localizedItemName = rememberLocalizedColorName(colorItem.nama)

                    Surface(
                        shape = ShapeControl,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        ),
                        modifier = Modifier.clickable { onColorSelected(colorItem) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val fallbackSwatch = MaterialTheme.colorScheme.outline
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(parseHexColorSafe(colorItem.hex, fallbackSwatch))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = localizedItemName,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = colorItem.hex,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (onViewAllColors != null && colors.isNotEmpty()) {
            OutlinedButton(
                onClick = onViewAllColors,
                shape = ShapeControl,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.all_colors_btn_open),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun colorFamilyTitleRes(family: ColorFamily): Int = when (family) {
    ColorFamily.MERAH -> R.string.color_family_merah
    ColorFamily.PINK -> R.string.color_family_pink
    ColorFamily.ORANYE -> R.string.color_family_oranye
    ColorFamily.KUNING -> R.string.color_family_kuning
    ColorFamily.HIJAU -> R.string.color_family_hijau
    ColorFamily.BIRU -> R.string.color_family_biru
    ColorFamily.UNGU -> R.string.color_family_ungu
    ColorFamily.COKELAT -> R.string.color_family_cokelat
    ColorFamily.NETRAL -> R.string.color_family_netral
}
