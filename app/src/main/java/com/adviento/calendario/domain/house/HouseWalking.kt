package com.adviento.calendario.domain.house

import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FurnitureLayer
import com.adviento.calendario.model.house.HouseState
import com.adviento.calendario.model.house.PlacedFurniture
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.model.house.RoomSize
import kotlin.math.abs

/** Una celda del piso de un ambiente. */
data class Cell(val x: Int, val y: Int)

/**
 * Por dónde se puede caminar en un ambiente: las celdas libres de muebles del piso (lo de la pared no
 * molesta). Los caminos van de celda en celda, también en diagonal, sin cortar esquinas de muebles.
 */
object HouseWalking {

    fun inside(size: RoomSize, cell: Cell) = cell.x in 0 until size.columns && cell.y in 0 until size.rows

    /** Las celdas ocupadas por muebles del piso en [room]. */
    fun blocked(state: HouseState, room: RoomId): Set<Cell> = buildSet {
        for (item in state.placements) {
            if (item.room != room || item.kind.layer != FurnitureLayer.Floor || item.on != null) continue
            val f = HouseRules.footprint(item)
            for (dx in 0 until f.width) for (dy in 0 until f.depth) add(Cell(item.x + dx, item.y + dy))
        }
    }

    /**
     * El camino más corto de [from] a [to] (sin incluir [from]; vacío si ya está ahí), o `null` si no se
     * puede llegar. [from] puede estar ocupada (si le pusieron un mueble encima, igual sale).
     */
    fun path(size: RoomSize, blocked: Set<Cell>, from: Cell, to: Cell): List<Cell>? {
        if (!inside(size, to) || to in blocked) return null
        if (from == to) return emptyList()
        val previous = HashMap<Cell, Cell>()
        val queue = ArrayDeque(listOf(from))
        previous[from] = from
        while (queue.isNotEmpty()) {
            val cell = queue.removeFirst()
            if (cell == to) break
            for (next in neighbors(size, blocked, cell)) {
                if (next in previous) continue
                previous[next] = cell
                queue.addLast(next)
            }
        }
        if (to !in previous) return null
        val path = ArrayList<Cell>()
        var cell = to
        while (cell != from) {
            path.add(cell)
            cell = previous.getValue(cell)
        }
        return path.asReversed()
    }

    private fun neighbors(size: RoomSize, blocked: Set<Cell>, cell: Cell): List<Cell> {
        fun free(x: Int, y: Int) = Cell(x, y).let { inside(size, it) && it !in blocked }
        val result = ArrayList<Cell>(8)
        for (dx in -1..1) for (dy in -1..1) {
            if (dx == 0 && dy == 0) continue
            val x = cell.x + dx
            val y = cell.y + dy
            if (!free(x, y)) continue
            // En diagonal solo si las dos celdas de al lado están libres: no se corta la esquina de un mueble.
            if (dx != 0 && dy != 0 && (!free(cell.x + dx, cell.y) || !free(cell.x, cell.y + dy))) continue
            result.add(Cell(x, y))
        }
        return result
    }

    /**
     * Dónde pararse para usar [item], de lo mejor a lo peor: del lado del frente primero, después los
     * costados y por último del otro lado. Lo de la pared (la tele) se mira desde unas filas más adelante.
     */
    fun useSpots(size: RoomSize, item: PlacedFurniture): List<List<Cell>> {
        val f = HouseRules.footprint(item)
        val x0 = item.x
        val x1 = item.x + f.width - 1
        if (item.kind.onWall) {
            val columns = (x0 - 1)..(x1 + 1)
            return listOf(2, 1, 3, 0).map { y -> columns.map { Cell(it, y) } }.map { spots -> spots.filter { inside(size, it) } }
        }
        val y0 = item.y
        val y1 = item.y + f.depth - 1
        val front = (x0..x1).map { Cell(it, y1 + 1) }
        val back = (x0..x1).map { Cell(it, y0 - 1) }
        val left = (y0..y1).map { Cell(x0 - 1, it) }
        val right = (y0..y1).map { Cell(x1 + 1, it) }
        val order = when (item.facing) {
            Facing.Front -> listOf(front, left + right, back)
            Facing.Back -> listOf(back, left + right, front)
            Facing.Left -> listOf(left, front + back, right)
            Facing.Right -> listOf(right, front + back, left)
        }
        return order.map { spots -> spots.filter { inside(size, it) } }
    }

    /**
     * El lugar para usar [item] más conveniente desde [from] y el camino hasta ahí, o `null` si no se
     * llega a ninguno.
     */
    fun routeToUse(size: RoomSize, blocked: Set<Cell>, from: Cell, item: PlacedFurniture): List<Cell>? {
        for (group in useSpots(size, item)) {
            val best = group.mapNotNull { spot -> path(size, blocked, from, spot) }.minByOrNull { it.size }
            if (best != null) return best
        }
        return null
    }

    /** La celda libre más cerca de [near] (la misma, si está libre), o `null` si el ambiente está lleno. */
    fun nearestFree(size: RoomSize, blocked: Set<Cell>, near: Cell): Cell? {
        var best: Cell? = null
        var bestDistance = Int.MAX_VALUE
        for (x in 0 until size.columns) for (y in 0 until size.rows) {
            val cell = Cell(x, y)
            if (cell in blocked) continue
            val distance = abs(x - near.x) * 2 + abs(y - near.y) * 3
            if (distance < bestDistance) {
                best = cell
                bestDistance = distance
            }
        }
        return best
    }
}
