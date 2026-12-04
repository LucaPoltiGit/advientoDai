package com.adviento.calendario.ui.screens.tree.components

import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.adviento.calendario.domain.tree.TreeCatalog
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Carga fuera del hilo principal las bolitas pedidas; las que faltan quedan sin imagen. */
@Composable
fun rememberOrnamentBitmaps(ids: Set<String>): State<Map<String, ImageBitmap>> {
    val assets = LocalContext.current.assets
    return produceState(emptyMap(), ids) {
        value = withContext(Dispatchers.IO) {
            ids.mapNotNull { id ->
                try {
                    assets.open(TreeCatalog.ornamentAsset(id)).use { stream ->
                        BitmapFactory.decodeStream(stream)?.let { id to it.asImageBitmap() }
                    }
                } catch (e: IOException) {
                    Log.w("OrnamentBitmaps", "Falta la bolita $id", e)
                    null
                }
            }.toMap()
        }
    }
}
