package com.adviento.calendario.ui.components.game16

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.adviento.calendario.ui.theme.PlatformerColors
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val COIN_ASSET = "game16/objects/coin.webp"

/** Cuadros de la moneda girando: 0 de frente, 3 de canto. */
const val COIN_FRAMES = 6

/** La hoja de la moneda, o `null` mientras carga (ahí se dibuja una redonda lisa). */
@Composable
fun rememberCoinImage(): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    val image by produceState(CoinImage.loaded) { value = CoinImage.load(context) }
    return image
}

/** Se carga una sola vez: se usa en el menú, la máquina y los niveles. */
private object CoinImage {
    @Volatile
    var loaded: ImageBitmap? = null
        private set

    suspend fun load(context: Context): ImageBitmap? = loaded ?: withContext(Dispatchers.IO) {
        try {
            context.assets.open(COIN_ASSET).use { BitmapFactory.decodeStream(it)?.asImageBitmap() }.also { loaded = it }
        } catch (e: IOException) {
            Log.w("CoinImage", "No se pudo leer $COIN_ASSET", e)
            null
        }
    }
}

/** El cuadro [frame] de la moneda, de [size] px de alto y centrado en [center]. */
fun DrawScope.drawCoinFrame(image: ImageBitmap, frame: Int, center: Offset, size: Float, alpha: Float = 1f) {
    val width = image.width / COIN_FRAMES
    val side = size.toInt().coerceAtLeast(1)
    drawImage(
        image,
        srcOffset = IntOffset(frame.mod(COIN_FRAMES) * width, 0),
        srcSize = IntSize(width, image.height),
        dstOffset = IntOffset((center.x - size / 2).toInt(), (center.y - size / 2).toInt()),
        dstSize = IntSize(side * width / image.height, side),
        alpha = alpha,
        filterQuality = FilterQuality.Medium,
    )
}

/** Moneda del contador: llena si ya se agarró, si no solo el contorno. */
fun DrawScope.drawCoinIcon(image: ImageBitmap?, center: Offset, size: Float, full: Boolean) {
    if (full && image != null) {
        drawCoinFrame(image, 0, center, size)
        return
    }
    drawCircle(if (full) PlatformerColors.coin else PlatformerColors.coinEmpty, size / 2, center)
    drawCircle(PlatformerColors.ink, size / 2, center, style = Stroke(size * 0.08f))
}

/** La moneda como pieza suelta (menú, máquina). */
@Composable
fun CoinIcon(full: Boolean, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    val image = rememberCoinImage()
    Canvas(modifier.size(size)) { drawCoinIcon(image, center, this.size.minDimension * 0.92f, full) }
}
