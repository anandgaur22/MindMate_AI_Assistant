package com.anandgaur.mindmateassistant.presentation.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Decode a content Uri into a software Bitmap, downsampled a little to keep memory reasonable. */
suspend fun Uri.toBitmap(context: Context): Bitmap? = withContext(Dispatchers.IO) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, this@toBitmap)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.isMutableRequired = false
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val max = 1536
                val (w, h) = info.size.width to info.size.height
                val largest = maxOf(w, h)
                if (largest > max) {
                    val scale = max.toFloat() / largest
                    decoder.setTargetSize((w * scale).toInt(), (h * scale).toInt())
                }
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, this@toBitmap)
        }
    }.getOrNull()
}
