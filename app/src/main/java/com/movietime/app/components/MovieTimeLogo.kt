package com.movietime.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movietime.app.R

// Vector-only MovieTime logo: a red rounded square with a white play arrow.
// No raster image is used anywhere inside the app UI; the generated icon
// image is only the outer launcher icon.
@Composable
fun MovieTimeLogo(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    cornerRadius: Dp = 28.dp,
    contentDescription: String? = null
) {
    val defaultDescription = stringResource(R.string.app_name)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = contentDescription ?: defaultDescription,
            tint = Color.White,
            modifier = Modifier.size(size * 0.62f)
        )
    }
}
