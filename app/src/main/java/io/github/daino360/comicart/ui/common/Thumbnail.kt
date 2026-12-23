package io.github.daino360.comicart.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.daino360.comicart.R
import io.github.daino360.comicart.model.ListingImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Small picture of a listing for the results list. Shows "No image" when the listing has none. */
@Composable
fun Thumbnail(image: ListingImage?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, image?.url) {
        value = if (image == null) {
            null
        } else {
            withContext(Dispatchers.IO) { ImageLoader.load(context, image.url, 360)?.asImageBitmap() }
        }
    }
    Box(
        modifier.size(width = 84.dp, height = 112.dp).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(loaded, image?.credit, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        } else if (image == null) {
            Text(
                stringResource(R.string.no_image_short),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
