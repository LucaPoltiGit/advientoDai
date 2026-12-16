package com.adviento.calendario.ui.screens.house.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.ui.components.game16.FurnitureAnimation
import com.adviento.calendario.ui.components.game16.label
import com.adviento.calendario.ui.components.game16.rememberAnimationSheet
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.theme.HouseColors
import com.adviento.calendario.ui.theme.Spacing
import kotlin.math.ceil

private val POPUP_SHAPE = RoundedCornerShape(20.dp)
private const val POPUP_ASPECT = 1.3f

/** Dónde termina la pared, dónde se apoya el mueble, cuánto mide y cuánto una celda (fracción del alto). */
private const val FLOOR_TOP = 0.64f
private const val FEET = 0.96f
private const val SPRITE = 0.88f
private const val CELL = 0.31f
private const val ROWS = 2

/** Dibujados cortados abajo: van al ras del borde, como si siguieran fuera de la ventanita. */
private val CUT_AT_BOTTOM = setOf(FurnitureKind.Counter)
private const val FEET_CUT = 1.03f

/**
 * Ventanita con alguien usando [kind]: la pared de [room] y su piso, solo ese mueble, la entrada una vez y
 * después el bucle (queda durmiendo, bañándose…). Va dentro de la pantalla (no es un diálogo: volverían las
 * barras del sistema). Se cierra con la cruz, tocando afuera o con "atrás". Con las animaciones del sistema
 * desactivadas queda quieta en el primer cuadro del bucle.
 */
@Composable
fun FurnitureUsePopup(
    kind: FurnitureKind,
    animation: FurnitureAnimation,
    room: RoomId,
    floor: FloorStyle,
    floorTexture: ImageBitmap?,
    wallTexture: ImageBitmap?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheet = rememberAnimationSheet(animation)
    val reduced = rememberReducedMotion()
    var frame by remember(animation) { mutableIntStateOf(if (reduced) animation.loop.first() else animation.frameAt(0f)) }
    if (sheet != null && !reduced) {
        LaunchedEffect(animation) {
            val start = withFrameNanos { it }
            while (true) frame = withFrameNanos { animation.frameAt((it - start) / 1e9f) }
        }
    }
    val description = stringResource(R.string.house_use_description, stringResource(kind.label))
    Box(
        modifier
            .fillMaxSize()
            .background(HouseColors.popupScrim)
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .padding(Spacing.md)
                .fillMaxHeight()
                .aspectRatio(POPUP_ASPECT, matchHeightConstraintsFirst = true)
                .clip(POPUP_SHAPE)
                .border(4.dp, HouseColors.frame, POPUP_SHAPE)
                // Tocar la ventanita no la cierra.
                .clickable(remember { MutableInteractionSource() }, indication = null) {},
        ) {
            // El fondo no cambia entre cuadros: va en su propia capa.
            Canvas(Modifier.fillMaxSize()) { drawPopupRoom(room, floor, floorTexture, wallTexture) }
            Canvas(Modifier.fillMaxSize().semantics { contentDescription = description }) {
                if (sheet != null) drawUse(animation, sheet, frame, if (kind in CUT_AT_BOTTOM) FEET_CUT else FEET)
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopEnd).padding(Spacing.sm).background(HouseColors.popup, CircleShape),
            ) {
                Icon(painterResource(R.drawable.ic_close), stringResource(R.string.house_use_close), tint = HouseColors.popupInk)
            }
        }
    }
}

private fun DrawScope.drawPopupRoom(room: RoomId, floor: FloorStyle, texture: ImageBitmap?, wallTexture: ImageBitmap?) {
    val cell = size.height * CELL
    val floorTop = size.height * FLOOR_TOP
    clipRect(bottom = floorTop) { drawWall(room, Rect(0f, 0f, size.width, floorTop), cell, wallTexture) }
    val rowHeight = (size.height - floorTop) / ROWS
    for (y in 0 until ROWS) for (x in 0 until ceil(size.width / cell).toInt()) {
        val top = floorTop + y * rowHeight
        drawFloorCell(Rect(x * cell, top, (x + 1) * cell, top + rowHeight), floor, texture, x, y)
    }
}

private fun DrawScope.drawUse(animation: FurnitureAnimation, sheet: ImageBitmap, frame: Int, feet: Float) {
    val source = animation.frameSize
    val side = (size.height * SPRITE).toInt()
    drawImage(
        sheet,
        srcOffset = IntOffset(frame % animation.columns * source, frame / animation.columns * source),
        srcSize = IntSize(source, source),
        dstOffset = IntOffset(((size.width - side) / 2).toInt(), (size.height * feet).toInt() - side),
        dstSize = IntSize(side, side),
        filterQuality = FilterQuality.Medium,
    )
}
