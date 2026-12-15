package com.adviento.calendario.domain.house

import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.HouseState
import com.adviento.calendario.model.house.PlacedFurniture
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.model.house.RoomSize
import kotlin.math.abs

/** Celdas que ocupa un mueble: [width] de ancho y [depth] de fondo. */
data class Footprint(val width: Int, val depth: Int)

/**
 * Reglas para acomodar los muebles en la cuadrícula de cada ambiente. Cada operación devuelve la casa
 * nueva, o `null` si no se puede (no entra, choca con otro o ya está puesto).
 *
 * Lo del piso no se pisa entre sí; lo de la pared (la tele) va en la primera fila y solo choca con otras
 * cosas de la pared, así puede ir arriba de un mueble.
 */
object HouseRules {

    fun footprint(kind: FurnitureKind, facing: Facing): Footprint = when (facing) {
        Facing.Front, Facing.Back -> Footprint(kind.width, kind.depth)
        Facing.Left, Facing.Right -> Footprint(kind.depth, kind.width)
    }

    fun footprint(item: PlacedFurniture): Footprint = footprint(item.kind, item.facing)

    /** ¿Entra [kind] mirando a [facing] con su esquina en ([x], [y])? [ignoreId] es el que se está moviendo. */
    fun fits(
        state: HouseState,
        room: RoomId,
        kind: FurnitureKind,
        x: Int,
        y: Int,
        facing: Facing,
        ignoreId: Long? = null,
    ): Boolean {
        if (facing !in kind.facings) return false
        val f = footprint(kind, facing)
        val size = state.sizeOf(room)
        if (x < 0 || y < 0 || x + f.width > size.columns) return false
        if (kind.onWall) {
            if (y != 0) return false
        } else if (y + f.depth > size.rows) {
            return false
        }
        return state.placements.none { other ->
            other.id != ignoreId && other.room == room && other.kind.onWall == kind.onWall &&
                overlaps(x, y, f, other.x, other.y, footprint(other))
        }
    }

    private fun overlaps(x: Int, y: Int, a: Footprint, ox: Int, oy: Int, b: Footprint) =
        x < ox + b.width && ox < x + a.width && y < oy + b.depth && oy < y + a.depth

    /**
     * Pone [kind] en el primer lugar libre de [room], de atrás hacia adelante. En cada fila prueba de
     * izquierda a derecha o, con [nearColumn] (la que se ve en el medio de la pantalla), de lo más cerca
     * de esa columna a lo más lejos.
     */
    fun placeAnywhere(state: HouseState, room: RoomId, kind: FurnitureKind, nearColumn: Int? = null): HouseState? {
        if (state.placements.any { it.kind == kind }) return null
        val facing = kind.facings.first()
        val width = footprint(kind, facing).width
        val size = state.sizeOf(room)
        val columns = (0 until size.columns).let { all ->
            if (nearColumn == null) all.toList() else all.sortedBy { x -> abs(x * 2 + width - 1 - nearColumn * 2) }
        }
        for (y in 0 until size.rows) for (x in columns) {
            if (fits(state, room, kind, x, y, facing)) {
                val item = PlacedFurniture(state.nextId, kind, room, x, y, facing)
                return state.copy(placements = state.placements + item, nextId = state.nextId + 1)
            }
        }
        return null
    }

    fun move(state: HouseState, id: Long, x: Int, y: Int): HouseState? {
        val item = state.placements.find { it.id == id } ?: return null
        if (!fits(state, item.room, item.kind, x, y, item.facing, ignoreId = id)) return null
        return state.replace(item.copy(x = x, y = y))
    }

    /**
     * Gira de a un cuarto de vuelta (frente, costado, espalda, el otro costado). Si girado no entra en el
     * mismo lugar, prueba corrido hasta lo que creció; si no entra de ninguna forma, pasa al siguiente giro.
     */
    fun rotate(state: HouseState, id: Long): HouseState? {
        val item = state.placements.find { it.id == id } ?: return null
        val facings = item.kind.facings
        if (facings.size < 2) return null
        val start = facings.indexOf(item.facing).coerceAtLeast(0)
        for (step in 1 until facings.size) {
            val facing = facings[(start + step) % facings.size]
            val f = footprint(item.kind, facing)
            for (dy in 0 downTo -(f.depth - 1)) for (dx in 0 downTo -(f.width - 1)) {
                val x = item.x + dx
                val y = item.y + dy
                if (fits(state, item.room, item.kind, x, y, facing, ignoreId = id)) {
                    return state.replace(item.copy(x = x, y = y, facing = facing))
                }
            }
        }
        return null
    }

    /** Lo saca de la casa: vuelve a la caja de muebles. */
    fun store(state: HouseState, id: Long): HouseState =
        state.copy(placements = state.placements.filterNot { it.id == id })

    fun setFloor(state: HouseState, room: RoomId, floor: FloorStyle): HouseState =
        state.copy(floors = state.floors + (room to floor))

    /**
     * Cambia el tamaño de [room], dentro de lo permitido. `null` si ya mide eso o si al achicarlo algún
     * mueble quedaría afuera.
     */
    fun resize(state: HouseState, room: RoomId, size: RoomSize): HouseState? {
        val limited = size.limited()
        if (limited == state.sizeOf(room)) return null
        val resized = state.copy(sizes = state.sizes + (room to limited))
        val allInside = state.placements.filter { it.room == room }
            .all { fits(resized, room, it.kind, it.x, it.y, it.facing, ignoreId = it.id) }
        return resized.takeIf { allInside }
    }

    /** Los muebles de [owned] que todavía no están puestos, en el orden en que se ganan. */
    fun inBox(owned: Collection<FurnitureKind>, state: HouseState): List<FurnitureKind> {
        val placed = state.placements.mapTo(HashSet()) { it.kind }
        return FurnitureKind.entries.filter { it in owned && it !in placed }
    }

    /** Orden de dibujo: lo de la pared primero y después de atrás hacia adelante. */
    fun drawOrder(items: List<PlacedFurniture>): List<PlacedFurniture> =
        items.sortedWith(compareBy({ !it.kind.onWall }, { it.y + footprint(it).depth }, { it.x }))

    private fun HouseState.replace(item: PlacedFurniture) =
        copy(placements = placements.map { if (it.id == item.id) item else it })
}
