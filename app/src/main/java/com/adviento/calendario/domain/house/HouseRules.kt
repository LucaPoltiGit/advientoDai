package com.adviento.calendario.domain.house

import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.FurnitureLayer
import com.adviento.calendario.model.house.FurnitureSource
import com.adviento.calendario.model.house.HouseState
import com.adviento.calendario.model.house.PlacedFurniture
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.model.house.RoomSize
import kotlin.math.abs

/** Un mueble en la caja y cuántos iguales hay. */
data class BoxItem(val kind: FurnitureKind, val count: Int)

/** Celdas que ocupa un mueble: [width] de ancho y [depth] de fondo. */
data class Footprint(val width: Int, val depth: Int)

/**
 * Reglas para acomodar los muebles en la cuadrícula de cada ambiente. Cada operación devuelve la casa
 * nueva, o `null` si no se puede (no entra, choca con otro o ya está puesto).
 *
 * Cada capa (piso, pared y alfombras) choca solo consigo misma: la tele puede ir arriba de un mueble y una
 * mesa sobre una alfombra. Lo apoyado en otro mueble va con él a todos lados.
 */
object HouseRules {

    /** Filas en las que se divide la pared, del piso al techo. */
    const val WALL_ROWS = 6

    /** Altura a la que se cuelga algo nuevo. */
    private const val WALL_DEFAULT_ROW = 2

    /** Con qué empieza la casa. */
    private val starter = listOf(
        PlacedFurniture(0, FurnitureKind.OldMattress, RoomId.Bedroom, 1, 0),
        PlacedFurniture(0, FurnitureKind.OldCrate, RoomId.Bedroom, 3, 0),
        PlacedFurniture(0, FurnitureKind.OldStove, RoomId.Living, 1, 0),
        PlacedFurniture(0, FurnitureKind.OldFridge, RoomId.Living, 2, 0),
        PlacedFurniture(0, FurnitureKind.OldCardboard, RoomId.Living, 6, 1),
        PlacedFurniture(0, FurnitureKind.OldArmchair, RoomId.Living, 5, 0),
        PlacedFurniture(0, FurnitureKind.OldTv, RoomId.Living, 8, 0),
        PlacedFurniture(0, FurnitureKind.OldTable, RoomId.Study, 4, 0),
        PlacedFurniture(0, FurnitureKind.OldToilet, RoomId.Bathroom, 4, 0),
        PlacedFurniture(0, FurnitureKind.OldChair, RoomId.Yard, 4, 1),
    )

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
            if (y + f.depth > WALL_ROWS || (kind.hangs && y + f.depth != WALL_ROWS)) return false
        } else if (y + f.depth > size.rows) {
            return false
        }
        return state.placements.none { other ->
            other.id != ignoreId && other.on == null && other.room == room && other.kind.layer == kind.layer &&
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
        if (state.placements.count { it.kind == kind } >= kind.copies) return null
        val facing = kind.facings.first()
        val width = footprint(kind, facing).width
        val size = state.sizeOf(room)
        val columns = (0 until size.columns).let { all ->
            if (nearColumn == null) all.toList() else all.sortedBy { x -> abs(x * 2 + width - 1 - nearColumn * 2) }
        }
        val rows = if (kind.onWall) (0 until WALL_ROWS).sortedBy { abs(it - WALL_DEFAULT_ROW) } else (0 until size.rows).toList()
        for (y in rows) for (x in columns) {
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
        return state.replace(item.copy(x = x, y = y, on = null, spot = 0))
    }

    /** Los lugares libres de [support] para apoyar cosas; [ignoreId] es lo que se está moviendo. */
    fun freeSpots(items: List<PlacedFurniture>, support: PlacedFurniture, ignoreId: Long? = null): List<Int> {
        val taken = items.filter { it.on == support.id && it.id != ignoreId }.map { it.spot }
        return (0 until support.kind.spots).filter { it !in taken }
    }

    /** Apoya la cosa chica [id] en el lugar [spot] de [supportId]. */
    fun putOn(state: HouseState, id: Long, supportId: Long, spot: Int): HouseState? {
        val item = state.placements.find { it.id == id } ?: return null
        val support = state.placements.find { it.id == supportId } ?: return null
        if (!item.kind.small || support.room != item.room) return null
        if (spot !in freeSpots(state.placements, support, ignoreId = id)) return null
        return state.replace(item.copy(x = support.x, y = support.y, on = supportId, spot = spot))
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
        if (item.on != null) return state.replace(item.copy(facing = facings[(start + 1) % facings.size]))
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

    /** Guarda en la caja todo lo que hay en [room]. */
    fun storeAll(state: HouseState, room: RoomId): HouseState =
        state.copy(placements = state.placements.filterNot { it.room == room })

    /** Lo saca de la casa, con lo que tenga apoyado: vuelve a la caja de muebles. */
    fun store(state: HouseState, id: Long): HouseState =
        state.copy(placements = state.placements.filterNot { it.id == id || it.on == id })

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
        val allInside = state.placements.filter { it.room == room && it.on == null }
            .all { fits(resized, room, it.kind, it.x, it.y, it.facing, ignoreId = it.id) }
        return resized.takeIf { allInside }
    }

    /** La casa guardada, lista para mostrar: con los muebles viejos la primera vez y todo en su lugar. */
    fun settle(state: HouseState): HouseState = fitAll(if (state.furnished) state else furnish(state))

    /** Pone los muebles viejos donde entren (si no, quedan en la caja). */
    private fun furnish(state: HouseState): HouseState {
        // La tele se guardaba en la fila 0, que antes era la única y ahora es la de abajo.
        val lifted = state.placements.map { if (it.kind == FurnitureKind.Tv) it.copy(y = WALL_DEFAULT_ROW) else it }
        return starter.fold(state.copy(furnished = true, placements = lifted)) { house, old ->
            if (!fits(house, old.room, old.kind, old.x, old.y, old.facing)) return@fold house
            house.copy(placements = house.placements + old.copy(id = house.nextId), nextId = house.nextId + 1)
        }
    }

    /**
     * Acomoda una casa guardada cuando algún mueble cambió de medidas entre versiones: el que se sale o pisa
     * a otro se corre hasta una celda por cada una de su ancho; si tampoco entra, vuelve a la caja.
     */
    private fun fitAll(state: HouseState): HouseState = state.placements.fold(state) { house, item ->
        // Ya volvió a la caja con el mueble en el que estaba apoyado.
        if (house.placements.none { it.id == item.id }) return@fold house
        if (item.on != null) {
            val support = house.placements.find { it.id == item.on }
            val rests = support != null && item.spot in freeSpots(house.placements, support, item.id)
            return@fold if (rests) house else store(house, item.id)
        }
        val width = footprint(item).width
        val x = (listOf(0) + (1..width).flatMap { listOf(-it, it) }).map { item.x + it }
            .firstOrNull { fits(house, item.room, item.kind, it, item.y, item.facing, ignoreId = item.id) }
        when (x) {
            item.x -> house
            null -> store(house, item.id)
            else -> house.replace(item.copy(x = x))
        }
    }

    /** Lo que se tiene ([owned], con cuántos de cada uno) y no está puesto: primero lo ganado y al final lo viejo. */
    fun inBox(owned: Map<FurnitureKind, Int>, state: HouseState): List<BoxItem> {
        val placed = state.placements.groupingBy { it.kind }.eachCount()
        return FurnitureKind.entries
            .sortedBy { it.source == FurnitureSource.Old }
            .map { BoxItem(it, (owned[it] ?: 0) - (placed[it] ?: 0)) }
            .filter { it.count > 0 }
    }

    /** Orden de dibujo: alfombras, pared y después de atrás hacia adelante; lo apoyado, justo después de su mueble. */
    fun drawOrder(items: List<PlacedFurniture>): List<PlacedFurniture> {
        val resting = items.filter { it.on != null }.groupBy { it.on }
        return items.filter { it.on == null }
            .sortedWith(compareBy({ drawLayers.indexOf(it.kind.layer) }, { it.y + footprint(it).depth }, { it.x }))
            .flatMap { listOf(it) + resting[it.id].orEmpty().sortedBy(PlacedFurniture::spot) }
    }

    private val drawLayers = listOf(FurnitureLayer.Rug, FurnitureLayer.Wall, FurnitureLayer.Floor)

    private fun HouseState.replace(item: PlacedFurniture) =
        copy(placements = placements.map { if (it.id == item.id) item else it })
}
