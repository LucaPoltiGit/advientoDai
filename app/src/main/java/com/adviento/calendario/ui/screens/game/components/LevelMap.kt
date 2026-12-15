package com.adviento.calendario.ui.screens.game.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.adviento.calendario.ui.screens.game.LevelEntry
import java.io.IOException
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "LevelMap"
private const val MAP_ASSET = "game16/menu.webp"

/** Proporción de la hoja (16:9). */
private const val MAP_ASPECT = 1344f / 756f

/** El centro de la baldosa de cada nivel, del 16 al 24, en fracciones de la hoja (siguiendo el camino). */
private val Plates = listOf(
    Offset(0.077f, 0.778f), Offset(0.199f, 0.744f), Offset(0.270f, 0.537f),
    Offset(0.395f, 0.530f), Offset(0.493f, 0.630f), Offset(0.603f, 0.738f),
    Offset(0.722f, 0.692f), Offset(0.811f, 0.740f), Offset(0.891f, 0.710f),
)

/** Ancho de cada cajita, como fracción del ancho de la hoja. */
private const val BOX_FRACTION = 0.066f

/**
 * El mapa de los 9 niveles: el dibujo del patio, el depósito y los techos llena la pantalla (si sobra
 * alto se recorta el cielo, nunca el camino) y cada nivel va parado en su baldosa.
 */
@Composable
fun LevelMap(levels: List<LevelEntry>, onPlay: (Int) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val map by produceState<ImageBitmap?>(null) { value = loadMap(context) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val mapWidth = maxOf(width, height * MAP_ASPECT)
        val mapHeight = mapWidth / MAP_ASPECT
        val left = (width - mapWidth) / 2
        val top = height - mapHeight
        Canvas(Modifier.fillMaxSize()) {
            map?.let {
                drawImage(
                    it,
                    dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                    dstSize = IntSize(mapWidth.roundToInt(), mapHeight.roundToInt()),
                    filterQuality = FilterQuality.Medium,
                )
            }
        }
        val density = LocalDensity.current
        val box = with(density) { (mapWidth * BOX_FRACTION).toDp() }.coerceAtLeast(48.dp)
        val boxPx = with(density) { box.toPx() }
        for ((level, plate) in levels.zip(Plates)) {
            Box(
                Modifier
                    .offset {
                        IntOffset(
                            (left + plate.x * mapWidth - boxPx / 2).roundToInt(),
                            (top + plate.y * mapHeight - boxPx).roundToInt(),
                        )
                    }
                    .size(box),
            ) { LevelBox(level, { onPlay(level.day) }) }
        }
    }
}

private suspend fun loadMap(context: Context): ImageBitmap? = withContext(Dispatchers.IO) {
    try {
        context.assets.open(MAP_ASSET).use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
    } catch (e: IOException) {
        Log.w(TAG, "No se pudo leer $MAP_ASSET", e)
        null
    }
}
