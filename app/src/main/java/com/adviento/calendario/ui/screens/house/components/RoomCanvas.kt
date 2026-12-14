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
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import com.adviento.calendario.domain.house.Cell
import com.adviento.calendario.domain.house.HouseResidents
import com.adviento.calendario.domain.house.ResidentBubble
import com.adviento.calendario.domain.house.ResidentSnapshot
import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.model.house.Resident
import com.adviento.calendario.ui.components.game16.CharacterArt
import androidx.compose.ui.draw.clipToBounds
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
import com.adviento.calendario.ui.components.game16.HouseArt

/** Un mueble que se está arrastrando: dónde quedaría y si entra ahí. */
private data class Drag(val item: PlacedFurniture, val grabX: Int, val grabY: Int, val point: Offset, val x: Int, val y: Int, val fits: Boolean)

/**
 * Un ambiente de la casa con sus muebles. Tocar un mueble lo elige (tocar el piso lo suelta);
 * arrastrarlo lo mueve por la cuadrícula: el lugar se pinta de verde si entra y de rojo si no.
 * Arrastrar el piso (o la pared) corre el ambiente de costado ([scroll], en px); un mueble arrastrado
 * contra un borde también lo corre.
 */
@Composable
fun RoomCanvas(
    room: RoomId,
    floor: FloorStyle,
    placements: List<PlacedFurniture>,
    selectedId: Long?,
    art: HouseArt,
    scroll: Float,
    fits: (PlacedFurniture, Int, Int) -> Boolean,
    onSelect: (Long?) -> Unit,
    onMove: (Long, Int, Int) -> Unit,
    onScroll: (Float) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    residents: RoomResidents = RoomResidents(),
) {
    var drag by remember { mutableStateOf<Drag?>(null) }
    val currentResidents by rememberUpdatedState(residents)
    val measurer = rememberTextMeasurer()
    val bubbleStyle = MaterialTheme.typography.bodyMedium.copy(color = HouseColors.bubbleText)
    // El texto de cada globito que se ve, ya resuelto.
    val bubbleTexts = residents.residents.mapNotNull { r -> r.bubble?.let { r.resident to stringResource(it.text(r.resident)) } }.toMap()
    var panning by remember { mutableStateOf(false) }
    val items by rememberUpdatedState(placements)
    val currentFits by rememberUpdatedState(fits)
    val currentScroll by rememberUpdatedState(scroll)

    Canvas(
        modifier
            .clipToBounds()
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(room) {
                detectTapGestures { point ->
                    val geometry = RoomGeometry(size.toSize(), room, currentScroll)
                    val layer = currentResidents
                    val resident = layer.residents.sortedByDescending { it.y }.firstOrNull { geometry.residentBounds(it).contains(point) }
                    when {
                        resident != null -> layer.onTap(resident.resident)
                        layer.selected != null -> {
                            val item = hit(geometry, items, art, point)
                            if (item != null) {
                                layer.onUse(item.id)
                            } else {
                                val (x, y) = geometry.cellAt(point)
                                layer.onWalk(Cell(x, y))
                            }
                        }
                        else -> onSelect(hit(geometry, items, art, point)?.id)
                    }
                }
            }
            .pointerInput(room) {
                detectDragGestures(
                    onDragStart = { point ->
                        val geometry = RoomGeometry(size.toSize(), room, currentScroll)
                        val item = hit(geometry, items, art, point)
                        if (item == null) {
                            panning = true
                            return@detectDragGestures
                        }
                        onSelect(item.id)
                        val (cx, cy) = geometry.cellAt(point)
                        drag = Drag(item, cx - item.x, cy - item.y, point, item.x, item.y, fits = true)
                    },
                    onDrag = { change, amount ->
                        if (panning) {
                            change.consume()
                            val geometry = RoomGeometry(size.toSize(), room, currentScroll)
                            onScroll((currentScroll - amount.x).coerceIn(0f, geometry.maxScroll))
                            return@detectDragGestures
                        }
                        val current = drag ?: return@detectDragGestures
                        change.consume()
                        var geometry = RoomGeometry(size.toSize(), room, currentScroll)
                        val point = current.point + amount
                        val edge = size.width * EDGE_FRACTION
                        val push = when {
                            point.x < edge -> -geometry.cell * EDGE_SPEED
                            point.x > size.width - edge -> geometry.cell * EDGE_SPEED
                            else -> 0f
                        }
                        if (push != 0f) {
                            val next = (currentScroll + push).coerceIn(0f, geometry.maxScroll)
                            onScroll(next)
                            geometry = RoomGeometry(size.toSize(), room, next)
                        }
                        val (x, y) = snap(geometry, current, point)
                        drag = current.copy(point = point, x = x, y = y, fits = currentFits(current.item, x, y))
                    },
                    onDragEnd = {
                        panning = false
                        val current = drag
                        drag = null
                        if (current != null && current.fits && (current.x != current.item.x || current.y != current.item.y)) {
                            onMove(current.item.id, current.x, current.y)
                        }
                    },
                    onDragCancel = {
                        panning = false
                        drag = null
                    },
                )
            },
    ) {
        val geometry = RoomGeometry(size, room, scroll)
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
        for (r in residents.residents) drawResidentShadow(geometry, r)
        // Muebles y habitantes de atrás hacia adelante: un habitante va delante de lo que termina en su fila.
        val people = residents.residents.sortedBy { it.y }
        var next = 0
        fun drawPeopleUpTo(depth: Float) {
            while (next < people.size && people[next].y + 0.5f <= depth) {
                val r = people[next++]
                drawResident(geometry, r, residents.art[r.resident.character], r.resident == residents.selected)
            }
        }
        for (item in shown) {
            if (!item.kind.onWall) drawPeopleUpTo(item.y + HouseRules.footprint(item).depth - 0.01f)
            if (item.id == selectedId && moving == null) {
                val spot = geometry.footprintRect(item)
                drawRect(HouseColors.fits, spot.topLeft, spot.size)
            }
            drawFurniture(geometry, item, art)
        }
        drawPeopleUpTo(Float.MAX_VALUE)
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
        for (r in residents.residents) {
            val text = bubbleTexts[r.resident] ?: continue
            val layout = measurer.measure(text, bubbleStyle, constraints = Constraints(maxWidth = (geometry.cell * 4).toInt().coerceAtLeast(1)))
            val limit = if (r.bubble is ResidentBubble.CantReach) HouseResidents.CANT_REACH_SECONDS else HouseResidents.USE_SECONDS
            drawBubble(geometry, r, layout, limit)
        }
        drawScrollBar(geometry)
    }
}

/** Los habitantes que se ven en el ambiente y qué hacer cuando se los toca. */
class RoomResidents(
    val residents: List<ResidentSnapshot> = emptyList(),
    /** El elegido: con él, tocar el piso lo hace caminar y tocar un mueble, usarlo. */
    val selected: Resident? = null,
    val art: Map<PlatformerCharacter, CharacterArt> = emptyMap(),
    val onTap: (Resident) -> Unit = {},
    val onWalk: (Cell) -> Unit = {},
    val onUse: (Long) -> Unit = {},
)

/** Barrita abajo que muestra qué parte del ambiente se ve, si no entra entero. */
private fun DrawScope.drawScrollBar(geometry: RoomGeometry) {
    if (geometry.maxScroll <= 0f) return
    val track = size.width * 0.3f
    val height = geometry.cell * 0.07f
    val top = size.height - height * 2.2f
    val left = (size.width - track) / 2
    drawRoundRect(HouseColors.scrollTrack, Offset(left, top), Size(track, height), CornerRadius(height / 2))
    val thumb = track * geometry.visibleFraction
    val thumbLeft = left + (track - thumb) * (geometry.scroll / geometry.maxScroll)
    drawRoundRect(HouseColors.scrollThumb, Offset(thumbLeft, top), Size(thumb, height), CornerRadius(height / 2))
}

/** Franja de cada costado donde un mueble arrastrado corre el ambiente, y cuánto por movimiento (en celdas). */
private const val EDGE_FRACTION = 0.08f
private const val EDGE_SPEED = 0.12f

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
