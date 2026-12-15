package com.adviento.calendario.ui.screens.house.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.adviento.calendario.domain.house.HouseRules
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
            val bottom = floorTop - cell * 0.75f
            return Rect(left + x * cell, bottom - cell * 0.25f, left + (x + f.width) * cell, bottom)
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
        val scale = item.kind.spriteScale * FILL * if (frontWidth != null) {
            item.kind.width * cell / frontWidth
        } else {
            spot.width / imageWidth
        }
        val width = imageWidth * scale
        val height = imageHeight * scale
        val bottom = if (item.kind.onWall) spot.bottom else spot.bottom - rowHeight * 0.12f
        return Rect(spot.center.x - width / 2, bottom - height, spot.center.x + width / 2, bottom)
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

    companion object {
        /** Lo que tiene que verse más grande que su lugar en el piso (la copa del palto sobresale). */
        private val FurnitureKind.spriteScale: Float
            get() = if (this == FurnitureKind.AvocadoTree) 1.7f else 1f

        /** Para cosas que no ocupan el piso, como la tele, la fila siempre es 0. */
        fun rowFor(kind: FurnitureKind, row: Int) = if (kind.onWall) 0 else row
    }
}
