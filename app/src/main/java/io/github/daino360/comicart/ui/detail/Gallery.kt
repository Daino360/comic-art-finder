package io.github.daino360.comicart.ui.detail

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.daino360.comicart.R
import io.github.daino360.comicart.model.ListingImage
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun Gallery(images: List<ListingImage>) {
    if (images.isEmpty()) {
        Text(stringResource(R.string.no_images))
        return
    }
    images.forEach { GalleryImage(it) }
}

@Composable
private fun GalleryImage(image: ListingImage) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, image.url) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val stream = if (image.url.startsWith("asset:")) {
                    context.assets.open(image.url.removePrefix("asset:"))
                } else {
                    URL(image.url).openStream()
                }
                stream.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
            }.getOrNull()
        }
    }
    var zoomed by remember { mutableStateOf(false) }
    val loaded = bitmap
    Column {
        if (loaded == null) {
            Text(stringResource(R.string.image_unavailable))
        } else {
            Image(loaded, image.credit, Modifier.fillMaxWidth().height(280.dp).clickable { zoomed = true })
        }
        Text(image.credit, style = MaterialTheme.typography.labelSmall)
    }
    if (zoomed && loaded != null) {
        Dialog(onDismissRequest = { zoomed = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            var scale by remember { mutableFloatStateOf(1f) }
            var offset by remember { mutableStateOf(Offset.Zero) }
            Box(
                Modifier.fillMaxSize().background(Color.Black).clipToBounds().pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 6f)
                        offset = if (scale == 1f) Offset.Zero else offset + pan
                    }
                },
            ) {
                Image(
                    loaded,
                    image.credit,
                    Modifier.fillMaxSize().graphicsLayer(
                        scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y,
                    ),
                )
            }
        }
    }
}
