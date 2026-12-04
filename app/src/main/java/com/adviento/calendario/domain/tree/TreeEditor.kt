package com.adviento.calendario.domain.tree

import com.adviento.calendario.model.GarlandWidth
import com.adviento.calendario.model.TreeItem
import com.adviento.calendario.model.TreePoint
import com.adviento.calendario.model.TreeState

/** Reglas para decorar: qué se puede poner, cómo se guarda un trazo y qué borra la goma. */
object TreeEditor {

    /** Bolitas ganadas que todavía no están en el árbol (cada una se pone una sola vez). */
    fun availableOrnaments(state: TreeState, kits: List<TreeKit>): List<String> {
        val placed = state.items.filterIsInstance<TreeItem.Ornament>().mapTo(HashSet()) { it.ornamentId }
        return kits.flatMap { it.ornaments }.filterNot { it in placed }
    }

    /** Pone la bolita en [at]; si no está disponible o cae fuera del pino, no cambia nada. */
    fun placeOrnament(state: TreeState, kits: List<TreeKit>, ornamentId: String, at: TreePoint): TreeState {
        if (ornamentId !in availableOrnaments(state, kits) || !TreeGeometry.isOnTree(at)) return state
        val point = at.clamped()
        return state.add(TreeItem.Ornament(state.nextId, ornamentId, point.x, point.y))
    }

    /**
     * Guarda una guirnalda si el color está ganado. Solo quedan los tramos sobre el pino con al
     * menos dos puntos separados; si el trazo cruzó la pared, cada tramo es una guirnalda aparte.
     */
    fun addGarland(state: TreeState, kits: List<TreeKit>, colorDay: Int, width: GarlandWidth, points: List<TreePoint>): TreeState {
        if (kits.none { it.day == colorDay }) return state
        return strokeRuns(points).fold(state) { acc, run -> acc.add(TreeItem.Garland(acc.nextId, colorDay, width, run)) }
    }

    fun addLights(state: TreeState, kits: List<TreeKit>, colorDay: Int, points: List<TreePoint>): TreeState {
        if (kits.none { it.day == colorDay }) return state
        return strokeRuns(points).fold(state) { acc, run -> acc.add(TreeItem.Lights(acc.nextId, colorDay, run)) }
    }

    /** Tramos del trazo que quedan sobre el pino, ya simplificados. */
    fun strokeRuns(points: List<TreePoint>): List<List<TreePoint>> =
        TreeGeometry.onTreeRuns(simplify(points)).filter { it.size >= 2 }

    /** La bolita de más arriba en [at], para arrastrarla. */
    fun ornamentAt(state: TreeState, at: TreePoint): TreeItem.Ornament? =
        state.items.lastOrNull { it is TreeItem.Ornament && TreeGeometry.hits(it, at) } as TreeItem.Ornament?

    /** Lleva la bolita [id] a [to] y la deja arriba de todo; si no existe o se suelta fuera del pino, no cambia nada. */
    fun moveOrnament(state: TreeState, id: Long, to: TreePoint): TreeState {
        if (!TreeGeometry.isOnTree(to)) return state
        val ornament = state.items.firstOrNull { it.id == id } as? TreeItem.Ornament ?: return state
        val point = to.clamped()
        return state.copy(items = state.items - ornament + ornament.copy(x = point.x, y = point.y))
    }

    /** Saca lo que está más arriba en [at]; si no hay nada, no cambia nada. */
    fun eraseAt(state: TreeState, at: TreePoint): TreeState {
        val target = state.items.lastOrNull { TreeGeometry.hits(it, at) } ?: return state
        return state.copy(items = state.items - target)
    }

    /** Recorta al lienzo y descarta puntos pegados al anterior. */
    fun simplify(points: List<TreePoint>): List<TreePoint> {
        val result = ArrayList<TreePoint>(points.size)
        for (point in points.map { it.clamped() }) {
            val last = result.lastOrNull()
            if (last == null || TreeGeometry.distance(last, point) >= TreeGeometry.MIN_POINT_DISTANCE) result += point
        }
        return result
    }

    private fun TreeState.add(item: TreeItem) = copy(items = items + item, nextId = nextId + 1)

    private fun TreePoint.clamped() = TreePoint(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
}
