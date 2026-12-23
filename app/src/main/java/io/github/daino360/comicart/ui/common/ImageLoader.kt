package io.github.daino360.comicart.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import java.io.ByteArrayOutputStream
import java.net.URL

/**
 * Loads an image from the app's own files ("asset:name.png") or from a web address, scaled down so that it
 * is not bigger than needed (keeps memory use low), and remembers recent ones.
 * Real listings only carry web addresses of images that their source allows us to show.
 */
object ImageLoader {
    private const val MAX_DOWNLOAD_BYTES = 12 * 1024 * 1024

    // Cache size is counted in kilobytes: 24 MB.
    private val cache = object : LruCache<String, Bitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    /** Blocking: call it from a background thread. Returns null if the image cannot be loaded. */
    fun load(context: Context, url: String, maxSidePx: Int): Bitmap? {
        val key = "$url@$maxSidePx"
        cache.get(key)?.let { return it }
        val bitmap = runCatching { decode(readBytes(context, url), maxSidePx) }.getOrNull() ?: return null
        cache.put(key, bitmap)
        return bitmap
    }

    private fun readBytes(context: Context, url: String): ByteArray {
        if (url.startsWith("asset:")) {
            return context.assets.open(url.removePrefix("asset:")).use { it.readBytes() }
        }
        val connection = URL(url).openConnection()
        connection.connectTimeout = 10_000
        connection.readTimeout = 15_000
        return connection.getInputStream().use { input ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                out.write(buffer, 0, read)
                require(out.size() <= MAX_DOWNLOAD_BYTES) { "image too large" }
            }
            out.toByteArray()
        }
    }

    private fun decode(bytes: ByteArray, maxSidePx: Int): Bitmap? {
        val bounds = BitmapFactory.Options()
        bounds.inJustDecodeBounds = true
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxSidePx || bounds.outHeight / (sample * 2) >= maxSidePx) sample *= 2
        val options = BitmapFactory.Options()
        options.inSampleSize = sample
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }
}
