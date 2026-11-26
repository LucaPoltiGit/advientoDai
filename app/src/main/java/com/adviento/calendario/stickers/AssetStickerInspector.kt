package com.adviento.calendario.stickers

import android.content.res.AssetManager
import android.graphics.BitmapFactory
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Revisa los archivos de `assets/` sin decodificar la imagen completa. */
class AssetStickerInspector(
    private val assets: AssetManager,
    private val ioDispatcher: CoroutineDispatcher,
) : StickerInspector {

    override suspend fun inspect(path: String): StickerFileInfo = withContext(ioDispatcher) {
        try {
            val bytes = assets.openFd(path).use { it.length }
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            assets.open(path).use { BitmapFactory.decodeStream(it, null, options) }
            StickerFileInfo(path, true, options.outWidth, options.outHeight, bytes, options.outMimeType)
        } catch (_: IOException) {
            StickerFileInfo(path, exists = false, width = 0, height = 0, bytes = 0, mimeType = null)
        }
    }
}
