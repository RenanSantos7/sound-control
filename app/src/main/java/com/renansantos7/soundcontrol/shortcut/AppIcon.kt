package com.renansantos7.soundcontrol.shortcut

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AppIcon(
    app: InstalledApp,
    size: Dp,
    loadIcon: (String) -> Drawable?,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val pixels = with(density) { size.roundToPx() }.coerceAtLeast(1)
    val drawable by produceState<Drawable?>(null, app.packageName) {
        value = withContext(Dispatchers.IO) { loadIcon(app.packageName) }
    }
    val image = remember(drawable, pixels) {
        drawable?.toBitmap(pixels, pixels)?.asImageBitmap()
    }
    if (image == null) {
        Spacer(modifier = modifier.size(size))
    } else {
        Image(
            bitmap = image,
            contentDescription = app.label,
            modifier = modifier.size(size),
        )
    }
}
