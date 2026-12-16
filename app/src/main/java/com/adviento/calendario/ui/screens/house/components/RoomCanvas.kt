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
import com.adviento.calendario.domain.house.Cell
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
import com.adviento.calendario.domain.house.FurnitureUse
import com.adviento.calendario.domain.house.HouseRules
import com.adviento.calendario.model.house.FurnitureLayer
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.PlacedFurniture
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.model.house.RoomSize
import com.adviento.calendario.ui.theme.HouseColors
import kotlin.math.roundToInt
import com.adviento.calendario.ui.components.game16.HouseArt

/** Un mueble que se está arrastrando: dónde quedaría ([placed]) y si entra ahí. */
private data class Drag(val item: PlacedFurniture, val grabX: Int, val grabY: Int, val point: Offset, val placed: PlacedFurniture, val fits: Boolean)

/**
 * Un ambiente de la casa con sus muebles. Sin ningún habitante elegido, tocar un mueble lo elige (para girarlo
 * o guardarlo) y tocar el piso lo suelta; con uno elegido, lo manda a usarlo o a caminar ([RoomResidents]);
 * arrastrarlo lo mueve por la cuadrícula: el lugar se pinta de verde si entra y de rojo si no.
 * Arrastrar el piso (o la pared) corre el ambiente de costado ([scroll], en px); un mueble arrastrado
 * contra un borde también lo corre. Una cosa chica soltada sobre una mesa o un estante queda apoyada ahí
 * ([onPutOn]). Las alfombras se arrastran solo si ya están elegidas: si no, taparían el piso.
 */
@Composable
fun RoomCanvas(
    room: RoomId,
    roomSize: RoomSize,
    floor: FloorStyle,
    placements: List<PlacedFurniture>,
    selectedId: Long?,
    art: HouseArt,
    scroll: Float,
    fits: (PlacedFurniture, Int, Int) -> Boolean,
    onSelect: (Long?) -> Unit,
    onMove: (Long, Int, Int) -> Unit,
    onPutOn: (Long, Long, Int) -> Unit,
    onScroll: (Float) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    residents: RoomResidents = RoomResidents(),
) {
    var drag by remember { mutableStateOf<Drag?>(null) }
    val currentResidents by rememberUpdatedState(residents)
    var panning by remember { mutableStateOf(false) }
    val items by rememberUpdatedState(placements)
    val currentSelected by rememberUpdatedState(selectedId)
    val currentFits by rememberUpdatedState(fits)
    val currentScroll by rememberUpdatedState(scroll)

    Canvas(
        modifier
            .clipToBounds()
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(room, roomSize) {
                detectTapGestures { point ->
                    val geometry = RoomGeometry(size.toSize(), room, roomSize, currentScroll)
                    val layer = currentResidents
                    val resident = layer.residents.sortedByDescending { it.y }.firstOrNull { geometry.residentBounds(it).contains(point) }
                    when {
                        resident != null -> layer.onTap(resident.resident)
                        layer.selected != null -> {
                            // Lo que no usa nadie no se toca: pasa al mueble en el que está apoyado o al piso.
                            val item = hit(geometry, items, art, point) { FurnitureUse.usersOf(it.kind).isNotEmpty() }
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
            .pointerInput(room, roomSize) {
                detectDragGestures(
                    onDragStart = { point ->
                        val geometry = RoomGeometry(size.toSize(), room, roomSize, currentScroll)
                        val item = hit(geometry, items, art, point) { it.kind.layer != FurnitureLayer.Rug || it.id == currentSelected }
                        if (item == null) {
                            panning = true
                            return@detectDragGestures
                        }
                        onSelect(item.id)
                        val (cx, cy) = if (item.kind.onWall) geometry.wallCellAt(point) else geometry.cellAt(point)
                        val grab = if (item.on != null) 0 to 0 else cx - item.x to cy - item.y
                        drag = Drag(item, grab.first, grab.second, point, item, fits = true)
                    },
                    onDrag = { change, amount ->
                        if (panning) {
                            change.consume()
                            val geometry = RoomGeometry(size.toSize(), room, roomSize, currentScroll)
                            onScroll((currentScroll - amount.x).coerceIn(0f, geometry.maxScroll))
                            return@detectDragGestures
                        }
                        val current = drag ?: return@detectDragGestures
                        change.consume()
                        var geometry = RoomGeometry(size.toSize(), room, roomSize, currentScroll)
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
                            geometry = RoomGeometry(size.toSize(), room, roomSize, next)
                        }
                        val resting = restingPlace(geometry, current.item, items, art, point)
                        drag = if (resting != null) {
                            current.copy(point = point, placed = resting, fits = true)
                        } else {
                            val (x, y) = snap(geometry, current, point)
                            current.copy(point = point, placed = current.item.copy(x = x, y = y, on = null), fits = currentFits(current.item, x, y))
                        }
                    },
                    onDragEnd = {
                        panning = false
                        val current = drag
                        drag = null
                        if (current != null && current.fits && current.placed != current.item) {
                            val placed = current.placed
                            if (placed.on != null) onPutOn(placed.id, placed.on, placed.spot) else onMove(placed.id, placed.x, placed.y)
                        }
                    },
                    onDragCancel = {
                        panning = false
                        drag = null
                    },
                )
            },
    ) {
        val geometry = RoomGeometry(size, room, roomSize, scroll)
        drawRoomBackdrop(geometry, art.wall(room))
        drawFloor(geometry, floor, art.floor(floor))
        val moving = drag
        val shown = if (moving == null) {
            placements
        } else {
            HouseRules.drawOrder(placements.map { if (it.id == moving.item.id) moving.placed else it })
        }
        if (moving != null || selectedId != null) drawGrid(geometry)
        // Las alfombras van al ras del piso: abajo de las sombras y de todo lo demás.
        for (item in shown) if (item.kind.layer == FurnitureLayer.Rug) drawFurniture(geometry, item, art, shown)
        for (item in shown) if (item.kind.layer == FurnitureLayer.Floor && item.on == null) drawShadow(geometry.footprintRect(item), item.kind.spriteScale)
        if (moving != null && moving.placed.on == null) {
            val spot = geometry.footprintRect(moving.placed)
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
            if (item.kind.layer == FurnitureLayer.Rug) continue
            if (item.kind.layer == FurnitureLayer.Floor && item.on == null) drawPeopleUpTo(item.y + HouseRules.footprint(item).depth - 0.01f)
            if (item.id == selectedId && moving == null && item.on == null) {
                val spot = geometry.footprintRect(item)
                drawRect(HouseColors.fits, spot.topLeft, spot.size)
            }
            drawFurniture(geometry, item, art, shown)
        }
        drawPeopleUpTo(Float.MAX_VALUE)
        val selected = shown.find { it.id == selectedId }
        if (selected != null) {
            drawRoundRect(
                HouseColors.selection,
                spriteBounds(geometry, selected, art, shown).topLeft,
                spriteBounds(geometry, selected, art, shown).size,
                CornerRadius(geometry.cell * 0.1f),
                style = Stroke(geometry.cell * 0.04f),
            )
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

/** El mueble de más adelante que está bajo el dedo, entre los que cumplen [accept]. */
private fun hit(
    geometry: RoomGeometry,
    items: List<PlacedFurniture>,
    art: HouseArt,
    point: Offset,
    accept: (PlacedFurniture) -> Boolean = { true },
): PlacedFurniture? = items.lastOrNull {
    accept(it) && (spriteBounds(geometry, it, art, items).contains(point) || (it.on == null && geometry.footprintRect(it).contains(point)))
}

/** [item] apoyado en el lugar libre más cercano del mueble que está bajo el dedo, si ahí se pueden apoyar cosas. */
private fun restingPlace(
    geometry: RoomGeometry,
    item: PlacedFurniture,
    items: List<PlacedFurniture>,
    art: HouseArt,
    point: Offset,
): PlacedFurniture? {
    if (!item.kind.small) return null
    val support = hit(geometry, items, art, point) { it.id != item.id && it.kind.spots > 0 } ?: return null
    val bounds = spriteBounds(geometry, support, art, items)
    val spot = HouseRules.freeSpots(items, support, ignoreId = item.id).minByOrNull {
        val at = support.kind.spotAt(it, support.facing)
        (Offset(bounds.left + bounds.width * at.x, bounds.top + bounds.height * at.y) - point).getDistanceSquared()
    } ?: return null
    return item.copy(x = support.x, y = support.y, on = support.id, spot = spot)
}

/** La celda donde queda el mueble arrastrado, sin salirse del ambiente. */
private fun snap(geometry: RoomGeometry, drag: Drag, point: Offset): Pair<Int, Int> {
    val kind = drag.item.kind
    val (cx, cy) = if (kind.onWall) geometry.wallCellAt(point) else geometry.cellAt(point)
    val f = HouseRules.footprint(drag.item)
    val room = geometry.roomSize
    val x = (cx - drag.grabX).coerceIn(0, room.columns - f.width)
    val lastRow = (if (kind.onWall) HouseRules.WALL_ROWS else room.rows) - f.depth
    val y = if (kind.hangs) lastRow else (cy - drag.grabY).coerceIn(0, lastRow)
    return x to y
}

private fun spriteBounds(geometry: RoomGeometry, item: PlacedFurniture, art: HouseArt, items: List<PlacedFurniture>): Rect {
    val image = art.furniture(item.kind, item.facing)
    val support = item.on?.let { id -> items.find { it.id == id } }
    if (support != null && image != null) {
        val own = geometry.spriteRect(item.copy(x = 0, y = 0), image.width, image.height, art.frontWidth(item.kind))
        return geometry.restingRect(own, spriteBounds(geometry, support, art, items), support.kind, support.facing, item.spot)
    }
    return if (image != null) {
        geometry.spriteRect(item, image.width, image.height, art.frontWidth(item.kind))
    } else {
        val spot = geometry.footprintRect(item)
        Rect(spot.left, spot.top - geometry.cell * 0.8f, spot.right, spot.bottom)
    }
}

private fun DrawScope.drawFurniture(geometry: RoomGeometry, item: PlacedFurniture, art: HouseArt, items: List<PlacedFurniture>) {
    val image = art.furniture(item.kind, item.facing)
    val rect = spriteBounds(geometry, item, art, items)
    if (image == null) {
        drawRoundRect(HouseColors.frameShade, rect.topLeft, rect.size, CornerRadius(geometry.cell * 0.1f))
        return
    }
    val l = rect.left.roundToInt()
    val t = rect.top.roundToInt()
    drawImage(image, dstOffset = IntOffset(l, t), dstSize = IntSize(rect.right.roundToInt() - l, rect.bottom.roundToInt() - t))
}

/** Sombra suave en el piso, del ancho del dibujo ([scale] de sus celdas; en las hojas se sacó la dibujada). */
private fun DrawScope.drawShadow(spot: Rect, scale: Float) {
    val inset = spot.width * (1 - 0.88f * scale.coerceAtMost(1f)) / 2
    drawOval(
        HouseColors.shadow,
        Offset(spot.left + inset, spot.bottom - spot.height * 0.55f),
        Size(spot.width - inset * 2, spot.height * 0.55f),
    )
}

private fun DrawScope.drawGrid(geometry: RoomGeometry) {
    val room = geometry.roomSize
    for (x in 0..room.columns) {
        val px = geometry.left + x * geometry.cell
        drawLine(HouseColors.gridLine, Offset(px, geometry.floorTop), Offset(px, geometry.floorBottom), 2f)
    }
    for (y in 0..room.rows) {
        val py = geometry.floorTop + y * geometry.rowHeight
        drawLine(HouseColors.gridLine, Offset(geometry.left, py), Offset(geometry.right, py), 2f)
    }
}
