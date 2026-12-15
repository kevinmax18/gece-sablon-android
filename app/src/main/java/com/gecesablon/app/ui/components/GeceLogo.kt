package com.gecesablon.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gecesablon.app.R

/**
 * Komponen logo GeCe bersama yang menampilkan aset logo secara bersih
 * tanpa bingkai atau latar belakang tambahan yang menimbulkan kotak hitam.
 */
@Composable
fun GeceLogo(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    shape: Shape = CircleShape,
    contentDescription: String? = null
) {
    Image(
        painter = painterResource(id = R.drawable.logo_gece),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(shape)
    )
}
