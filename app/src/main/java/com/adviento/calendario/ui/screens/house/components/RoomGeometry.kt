package com.adviento.calendario.ui.screens.house.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.adviento.calendario.domain.house.HouseRules
import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.PlacedFurniture
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.model.house.RoomSize
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** Alto de la pared del fondo, en celdas. */
private const val WALL_CELLS = 2.7f

/** Cuánto mide de alto una fila del piso respecto de su ancho: la vista es apenas desde arriba. */
private const val DEPTH = 0.58f

/** Lo que ocupa el marco de la casita alrededor, en celdas. */
private const val FRAME_CELLS = 0.35f

/** El dibujo ocupa casi todo el ancho de sus celdas. */
private const val FILL = 0.94f

/** Filas con las que se calcula el tamaño de la celda: así es igual en todos los ambientes. */
private const val REFERENCE_ROWS = 4

/** Celdas que se ven a lo ancho como mínimo (en pantallas muy anchas y bajas). */
private const val MIN_VISIBLE_COLUMNS = 6

/**
 * Dónde cae cada celda del ambiente en pantalla. La pared ocupa arriba, el piso abajo; un mueble se
 * apoya sobre el borde de adelante de sus celdas y se escala para llenar su ancho.
 *
 * La celda sale del alto (igual en todos los ambientes): si el ambiente no entra a lo ancho, se corre
 * [scroll] px hacia la izquierda (de 0 a [maxScroll]).
 */
class RoomGeometry(val size: Size, val room: RoomId, val roomSize: RoomSize, scroll: Float = 0f) {
    val cell: Float = min(
        size.width / (MIN_VISIBLE_COLUMNS + FRAME_CELLS * 2),
        size.height / (WALL_CELLS + max(roomSize.rows, REFERENCE_ROWS) * DEPTH + FRAME_CELLS * 2),
    )
    val rowHeight = cell * DEPTH
    private val wallRow = cell * WALL_CELLS / HouseRules.WALL_ROWS
    private val contentWidth = (roomSize.columns + FRAME_CELLS * 2) * cell
    val maxScroll: Float = max(0f, contentWidth - size.width)
    val scroll: Float = scroll.coerceIn(0f, maxScroll)
    val left = if (maxScroll == 0f) (size.width - roomSize.columns * cell) / 2 else FRAME_CELLS * cell - this.scroll
    val right = left + roomSize.columns * cell
    val wallTop = (size.height - (WALL_CELLS + roomSize.rows * DEPTH) * cell) / 2
    val floorTop = wallTop + WALL_CELLS * cell
    val floorBottom = floorTop + roomSize.rows * rowHeight
    val frame = FRAME_CELLS * cell

    val wall get() = Rect(left, wallTop, right, floorTop)
    val floor get() = Rect(left, floorTop, right, floorBottom)

    fun cellRect(x: Int, y: Int) = Rect(left + x * cell, floorTop + y * rowHeight, left + (x + 1) * cell, floorTop + (y + 1) * rowHeight)

    fun footprintRect(item: PlacedFurniture, x: Int = item.x, y: Int = item.y): Rect {
        val f = HouseRules.footprint(item)
        if (item.kind.onWall) {
            return Rect(left + x * cell, floorTop - (y + f.depth) * wallRow, left + (x + f.width) * cell, floorTop - y * wallRow)
        }
        return Rect(left + x * cell, floorTop + y * rowHeight, left + (x + f.width) * cell, floorTop + (y + f.depth) * rowHeight)
    }

    /**
     * Dónde va el dibujo ([imageWidth] x [imageHeight] px) del mueble puesto en ([x], [y]). Todas las vistas
     * usan la escala del frente ([frontWidth] px llena el ancho del mueble de frente): así, al girarlo, no se
     * agranda ni se achica. Sin [frontWidth], la vista llena el ancho de sus celdas.
     */
    fun spriteRect(item: PlacedFurniture, imageWidth: Int, imageHeight: Int, frontWidth: Int?, x: Int = item.x, y: Int = item.y): Rect {
        val spot = footprintRect(item, x, y)
        if (item.kind.isCarpetPiece) return spot
        val scale = item.kind.spriteScale * (if (item.kind.fillsCells) 1f else FILL) * if (frontWidth != null) {
            item.kind.width * cell / frontWidth
        } else {
            spot.width / imageWidth
        }
        val width = imageWidth * scale
        val height = imageHeight * scale
        val bottom = when {
            item.kind.hangs -> spot.top + height
            item.kind.onWall || item.kind.fillsCells -> spot.bottom
            else -> spot.bottom - rowHeight * 0.12f
        }
        return Rect(spot.center.x - width / 2, bottom - height, spot.center.x + width / 2, bottom)
    }

    /** El dibujo [sprite] de una cosa chica, llevado al lugar [spot] de su mueble, que se ve en [support]. */
    fun restingRect(sprite: Rect, support: Rect, kind: FurnitureKind, facing: Facing, spot: Int): Rect {
        val at = kind.spotAt(spot, facing)
        val x = support.left + support.width * at.x
        val bottom = support.top + support.height * at.y
        return Rect(x - sprite.width / 2, bottom - sprite.height, x + sprite.width / 2, bottom)
    }

    /** Qué parte del ambiente se ve, de 0 a 1 (para la barrita de abajo). */
    val visibleFraction: Float get() = min(1f, size.width / contentWidth)

    /** La columna que queda en el medio de la pantalla. */
    fun centerColumn(): Int = floor((size.width / 2 - left) / cell).toInt().coerceIn(0, roomSize.columns - 1)

    /** Centro de una celda en pantalla (para caminar). Acepta medias celdas. */
    fun cellCenter(x: Float, y: Float) = Offset(left + (x + 0.5f) * cell, floorTop + (y + 0.5f) * rowHeight)

    /** La celda bajo [point] (puede quedar afuera de la cuadrícula: lo decide quien la usa). */
    fun cellAt(point: Offset): Pair<Int, Int> =
        floor((point.x - left) / cell).toInt() to floor((point.y - floorTop) / rowHeight).toInt()

    /** La columna y la fila de la pared (contada desde el piso) bajo [point]. */
    fun wallCellAt(point: Offset): Pair<Int, Int> =
        floor((point.x - left) / cell).toInt() to floor((floorTop - point.y) / wallRow).toInt()
}
