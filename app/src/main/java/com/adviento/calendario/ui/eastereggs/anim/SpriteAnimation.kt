package com.adviento.calendario.ui.eastereggs.anim

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.adviento.calendario.ui.components.rememberReducedMotion
import java.io.IOException
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private sealed interface SheetImage {
    data object Loading : SheetImage
    data object Missing : SheetImage
    data class Ready(val bitmap: ImageBitmap) : SheetImage
}

/**
 * Dibuja un solo cuadro de [sheet] y avanza al siguiente mientras [playing]. Se ve nítido (pixel art,
 * salvo [SpriteSheet.smooth]), entra completo en el espacio disponible y apoyado abajo. Si falta el archivo se ve [fallback].
 * Con animaciones reducidas queda en el primer cuadro.
 */
@Composable
fun SpriteAnimation(
    sheet: SpriteSheet,
    modifier: Modifier = Modifier,
    playing: Boolean = true,
    faceRight: Boolean = sheet.facesRight,
    contentDescription: String? = null,
    fallback: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val reduced = rememberReducedMotion()
    val image by produceState<SheetImage>(SheetImage.Loading, sheet.asset) {
        value = loadSheet(context, sheet.asset)
    }
    var frame by remember(sheet) { mutableIntStateOf(0) }
    val animate = playing && !reduced
    LaunchedEffect(sheet, animate) {
        if (!animate) return@LaunchedEffect
        val step = 1_000L / sheet.fps.coerceAtLeast(1)
        while (true) {
            delay(step)
            frame = (frame + 1) % sheet.frames
        }
    }
    val semantics = if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier

    when (val current = image) {
        SheetImage.Loading -> Box(modifier)
        SheetImage.Missing -> Box(modifier.then(semantics)) { fallback() }
        is SheetImage.Ready -> Canvas(modifier.then(semantics).fillMaxSize()) {
            drawSpriteFrame(sheet, current.bitmap, frame, Offset.Zero, size, mirror = faceRight != sheet.facesRight)
        }
    }
}

/**
 * Dibuja siempre el cuadro [frame] de [sheet] (quien lo usa decide cuándo cambiarlo). Entra completo
 * y apoyado abajo. Si falta el archivo se ve [fallback].
 */
@Composable
fun SpriteFrame(
    sheet: SpriteSheet,
    frame: Int,
    modifier: Modifier = Modifier,
    faceRight: Boolean = sheet.facesRight,
    contentDescription: String? = null,
    fallback: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val image by produceState<SheetImage>(SheetImage.Loading, sheet.asset) {
        value = loadSheet(context, sheet.asset)
    }
    val semantics = if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier
    when (val current = image) {
        SheetImage.Loading -> Box(modifier)
        SheetImage.Missing -> Box(modifier.then(semantics)) { fallback() }
        is SheetImage.Ready -> Canvas(modifier.then(semantics).fillMaxSize()) {
            drawSpriteFrame(sheet, current.bitmap, frame, Offset.Zero, size, mirror = faceRight != sheet.facesRight)
        }
    }
}

/** La tira de [sheet] ya cargada, o `null` mientras carga o si falta el archivo. */
@Composable
fun rememberSpriteBitmap(sheet: SpriteSheet): ImageBitmap? {
    val context = LocalContext.current
    val image by produceState<SheetImage>(SheetImage.Loading, sheet.asset) {
        value = loadSheet(context, sheet.asset)
    }
    return (image as? SheetImage.Ready)?.bitmap
}

/**
 * Dibuja el cuadro [frame] de [sheet] dentro del rectángulo [topLeft]/[area]: entra completo,
 * centrado y apoyado abajo. [mirror] lo da vuelta de izquierda a derecha.
 */
fun DrawScope.drawSpriteFrame(
    sheet: SpriteSheet,
    bitmap: ImageBitmap,
    frame: Int,
    topLeft: Offset,
    area: Size,
    mirror: Boolean = false,
    alpha: Float = 1f,
) {
    val fit = min(area.width / sheet.frameWidth, area.height / sheet.frameHeight)
    val width = (sheet.frameWidth * fit).roundToInt()
    val height = (sheet.frameHeight * fit).roundToInt()
    val left = (topLeft.x + (area.width - width) / 2).roundToInt()
    val top = (topLeft.y + area.height - height).roundToInt()
    scale(scaleX = if (mirror) -1f else 1f, scaleY = 1f, pivot = Offset(left + width / 2f, top + height / 2f)) {
        drawImage(
            image = bitmap,
            srcOffset = IntOffset(frame.coerceIn(0, sheet.frames - 1) * sheet.frameWidth, 0),
            srcSize = IntSize(sheet.frameWidth, sheet.frameHeight),
            dstOffset = IntOffset(left, top),
            dstSize = IntSize(width, height),
            alpha = alpha,
            filterQuality = if (sheet.smooth) FilterQuality.Medium else FilterQuality.None,
        )
    }
}

private suspend fun loadSheet(context: Context, asset: String): SheetImage = withContext(Dispatchers.IO) {
    try {
        val bitmap = context.assets.open(asset).use { BitmapFactory.decodeStream(it) }
        if (bitmap == null) SheetImage.Missing else SheetImage.Ready(bitmap.asImageBitmap())
    } catch (_: IOException) {
        SheetImage.Missing
    }
}
