package com.renansantos7.soundcontrol.shortcut

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.core.graphics.drawable.toBitmap

@Composable
fun AppIcon(app: InstalledApp, size: Dp, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val pixels = with(density) { size.roundToPx() }.coerceAtLeast(1)
    val image = remember(app.packageName, pixels) {
        app.icon.toBitmap(pixels, pixels).asImageBitmap()
    }
    Image(
        bitmap = image,
        contentDescription = app.label,
        modifier = modifier.size(size),
    )
}
