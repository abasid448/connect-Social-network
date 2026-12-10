package com.abcoding.connect.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.ImagePainter
import coil.compose.rememberImagePainter

/**
 * An image from a URL: a bundled `android.resource://` picture, a photo the user picked
 * (`content://`), or — once the app talks to its server — `https://`. One loader for all
 * three, so a screen never cares where a picture came from.
 *
 * Until it has loaded, the image's bounds are a neutral fill rather than a hole; the fill
 * goes once the picture is in, so a transparent logo keeps its transparency.
 */
@Composable
fun RemoteImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val painter = rememberImagePainter(data = url)
    val loaded = painter.state is ImagePainter.State.Success
    Image(
        painter = painter,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = if (loaded) modifier else modifier.background(MaterialTheme.colorScheme.surfaceVariant),
    )
}
