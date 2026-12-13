package com.adviento.calendario.ui.screens.house.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import com.adviento.calendario.domain.house.HouseRules
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.PlacedFurniture
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.ui.theme.HouseColors
import kotlin.math.roundToInt

/** Un mueble que se está arrastrando: dónde quedaría y si entra ahí. */
private data class Drag(val item: PlacedFurniture, val grabX: Int, val grabY: Int, val point: Offset, val x: Int, val y: Int, val fits: Boolean)

/**
 * Un ambiente de la casa con sus muebles. Tocar un mueble lo elige (tocar el piso lo suelta);
 * arrastrarlo lo mueve por la cuadrícula: el lugar se pinta de verde si entra y de rojo si no.
 */
@Composable
fun RoomCanvas(
    room: RoomId,
    floor: FloorStyle,
    placements: List<PlacedFurniture>,
    selectedId: Long?,
    art: HouseArt,
    fits: (PlacedFurniture, Int, Int) -> Boolean,
    onSelect: (Long?) -> Unit,
    onMove: (Long, Int, Int) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    var drag by remember { mutableStateOf<Drag?>(null) }
    val items by rememberUpdatedState(placements)
    val currentFits by rememberUpdatedState(fits)

    Canvas(
        modifier
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(room) {
                detectTapGestures { point ->
                    val geometry = RoomGeometry(size.toSize(), room)
                    onSelect(hit(geometry, items, art, point)?.id)
                }
            }
            .pointerInput(room) {
                detectDragGestures(
                    onDragStart = { point ->
                        val geometry = RoomGeometry(size.toSize(), room)
                        val item = hit(geometry, items, art, point) ?: return@detectDragGestures
                        onSelect(item.id)
                        val (cx, cy) = geometry.cellAt(point)
                        drag = Drag(item, cx - item.x, cy - item.y, point, item.x, item.y, fits = true)
                    },
                    onDrag = { change, amount ->
                        val current = drag ?: return@detectDragGestures
                        change.consume()
                        val geometry = RoomGeometry(size.toSize(), room)
                        val point = current.point + amount
                        val (x, y) = snap(geometry, current, point)
                        drag = current.copy(point = point, x = x, y = y, fits = currentFits(current.item, x, y))
                    },
                    onDragEnd = {
                        val current = drag
                        drag = null
                        if (current != null && current.fits && (current.x != current.item.x || current.y != current.item.y)) {
                            onMove(current.item.id, current.x, current.y)
                        }
                    },
                    onDragCancel = { drag = null },
                )
            },
    ) {
        val geometry = RoomGeometry(size, room)
        drawRoomBackdrop(geometry)
        drawFloor(geometry, floor, art.floor(floor))
        val moving = drag
        val shown = if (moving == null) {
            placements
        } else {
            HouseRules.drawOrder(placements.map { if (it.id == moving.item.id) it.copy(x = moving.x, y = moving.y) else it })
        }
        if (moving != null || selectedId != null) drawGrid(geometry)
        for (item in shown) if (!item.kind.onWall) drawShadow(geometry.footprintRect(item))
        if (moving != null) {
            val spot = geometry.footprintRect(moving.item, moving.x, moving.y)
            drawRect(if (moving.fits) HouseColors.fits else HouseColors.blocked, spot.topLeft, spot.size)
        }
        for (item in shown) {
            if (item.id == selectedId && moving == null) {
                val spot = geometry.footprintRect(item)
                drawRect(HouseColors.fits, spot.topLeft, spot.size)
            }
            drawFurniture(geometry, item, art)
        }
        val selected = shown.find { it.id == selectedId }
        if (selected != null) {
            drawRoundRect(
                HouseColors.selection,
                spriteBounds(geometry, selected, art).topLeft,
                spriteBounds(geometry, selected, art).size,
                CornerRadius(geometry.cell * 0.1f),
                style = Stroke(geometry.cell * 0.04f),
            )
        }
    }
}

/** El mueble de más adelante que está bajo el dedo. */
private fun hit(geometry: RoomGeometry, items: List<PlacedFurniture>, art: HouseArt, point: Offset): PlacedFurniture? =
    items.lastOrNull { spriteBounds(geometry, it, art).contains(point) || geometry.footprintRect(it).contains(point) }

/** La celda donde queda el mueble arrastrado, sin salirse del ambiente. */
private fun snap(geometry: RoomGeometry, drag: Drag, point: Offset): Pair<Int, Int> {
    val (cx, cy) = geometry.cellAt(point)
    val f = HouseRules.footprint(drag.item)
    val room = geometry.room
    val x = (cx - drag.grabX).coerceIn(0, room.columns - f.width)
    val y = RoomGeometry.rowFor(drag.item.kind, (cy - drag.grabY).coerceIn(0, room.rows - f.depth))
    return x to y
}

private fun spriteBounds(geometry: RoomGeometry, item: PlacedFurniture, art: HouseArt): Rect {
    val image = art.furniture(item.kind, item.facing)
    return if (image != null) {
        geometry.spriteRect(item, image.width, image.height, art.frontWidth(item.kind))
    } else {
        val spot = geometry.footprintRect(item)
        Rect(spot.left, spot.top - geometry.cell * 0.8f, spot.right, spot.bottom)
    }
}

private fun DrawScope.drawFurniture(geometry: RoomGeometry, item: PlacedFurniture, art: HouseArt) {
    val image = art.furniture(item.kind, item.facing)
    val rect = spriteBounds(geometry, item, art)
    if (image == null) {
        drawRoundRect(HouseColors.frameShade, rect.topLeft, rect.size, CornerRadius(geometry.cell * 0.1f))
        return
    }
    val l = rect.left.roundToInt()
    val t = rect.top.roundToInt()
    drawImage(image, dstOffset = IntOffset(l, t), dstSize = IntSize(rect.right.roundToInt() - l, rect.bottom.roundToInt() - t))
}

/** Sombra suave en el piso, igual para todos los muebles (en las hojas se sacó la dibujada). */
private fun DrawScope.drawShadow(spot: Rect) {
    val inset = spot.width * 0.06f
    drawOval(
        HouseColors.shadow,
        Offset(spot.left + inset, spot.bottom - spot.height * 0.55f),
        Size(spot.width - inset * 2, spot.height * 0.55f),
    )
}

private fun DrawScope.drawGrid(geometry: RoomGeometry) {
    val room = geometry.room
    for (x in 0..room.columns) {
        val px = geometry.left + x * geometry.cell
        drawLine(HouseColors.gridLine, Offset(px, geometry.floorTop), Offset(px, geometry.floorBottom), 2f)
    }
    for (y in 0..room.rows) {
        val py = geometry.floorTop + y * geometry.rowHeight
        drawLine(HouseColors.gridLine, Offset(geometry.left, py), Offset(geometry.right, py), 2f)
    }
}
