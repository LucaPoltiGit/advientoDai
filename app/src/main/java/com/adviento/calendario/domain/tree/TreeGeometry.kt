package com.adviento.calendario.domain.tree

import com.adviento.calendario.model.GarlandWidth
import com.adviento.calendario.model.TreeItem
import com.adviento.calendario.model.TreePoint
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.pow

/**
 * Medidas del lienzo del arbolito. Todo se expresa en "anchos" de lienzo: x va de 0 a 1 y el
 * alto mide `1 / ASPECT` anchos, así las distancias valen lo mismo en las dos direcciones.
 */
object TreeGeometry {
    /** Ancho / alto del lienzo. */
    const val ASPECT = 0.72f

    /** Diámetro de una bolita puesta. */
    const val ORNAMENT_SIZE = 0.115f

    /** Grosor del cable de luces; las lamparitas se separan [LIGHT_SPACING]. */
    const val LIGHTS_WIDTH = 0.012f
    const val LIGHT_SPACING = 0.055f

    /** Distancia mínima entre puntos de un trazo: menos que esto se descarta. */
    const val MIN_POINT_DISTANCE = 0.008f

    /** Margen extra para que tocar un trazo finito con la goma sea fácil. */
    const val ERASE_TOLERANCE = 0.035f

    /** Un piso del pino: arriba, abajo y medio ancho, en proporción del lienzo. */
    data class Tier(val top: Float, val bottom: Float, val halfWidth: Float)

    /** La silueta del pino, de arriba hacia abajo; la usan el dibujo y la regla de "solo en el árbol". */
    val TIERS = listOf(
        Tier(0.085f, 0.27f, 0.19f),
        Tier(0.17f, 0.43f, 0.28f),
        Tier(0.30f, 0.59f, 0.36f),
        Tier(0.44f, 0.75f, 0.43f),
        Tier(0.58f, 0.90f, 0.48f),
    )
    const val TRUNK_TOP = 0.86f
    const val TRUNK_BOTTOM = 0.965f
    const val TRUNK_HALF_WIDTH = 0.055f

    /** Cuánto se puede salir un adorno del borde del pino, en anchos de lienzo. */
    const val ON_TREE_MARGIN = 0.035f

    /** ¿[p] cae sobre el pino (o apenas afuera)? La pared y la estrella no cuentan. */
    fun isOnTree(p: TreePoint): Boolean {
        val dx = abs(p.x - 0.5f)
        val marginY = ON_TREE_MARGIN * ASPECT
        val onTrunk = dx <= TRUNK_HALF_WIDTH + ON_TREE_MARGIN && p.y in TRUNK_TOP..TRUNK_BOTTOM + marginY
        return onTrunk || TIERS.any { tier ->
            val height = tier.bottom - tier.top
            // La falda baja un poco más por los festones del borde.
            if (p.y < tier.top - marginY || p.y > tier.bottom + height * HEM_DIP + marginY) return@any false
            val fraction = ((p.y - tier.top) / height).coerceIn(0f, 1f)
            dx <= tier.halfWidth * fraction.pow(SIDE_CURVE) + ON_TREE_MARGIN
        }
    }

    /** Parte un trazo en los tramos que caen sobre el pino; lo que va por la pared se descarta. */
    fun onTreeRuns(points: List<TreePoint>): List<List<TreePoint>> {
        val runs = mutableListOf<List<TreePoint>>()
        var current = mutableListOf<TreePoint>()
        for (point in points) {
            if (isOnTree(point)) {
                current += point
            } else if (current.isNotEmpty()) {
                runs += current
                current = mutableListOf()
            }
        }
        if (current.isNotEmpty()) runs += current
        return runs
    }

    private const val HEM_DIP = 0.08f
    private const val SIDE_CURVE = 0.85f

    fun garlandWidth(width: GarlandWidth): Float = when (width) {
        GarlandWidth.Thin -> 0.03f
        GarlandWidth.Medium -> 0.048f
        GarlandWidth.Thick -> 0.07f
    }

    /** Distancia entre dos puntos normalizados, en anchos de lienzo. */
    fun distance(a: TreePoint, b: TreePoint): Float = hypot(a.x - b.x, (a.y - b.y) / ASPECT)

    /** Distancia de [p] al segmento [a]–[b], en anchos de lienzo. */
    fun distanceToSegment(p: TreePoint, a: TreePoint, b: TreePoint): Float {
        val ax = a.x; val ay = a.y / ASPECT
        val dx = b.x - ax; val dy = b.y / ASPECT - ay
        val px = p.x; val py = p.y / ASPECT
        val lengthSquared = dx * dx + dy * dy
        val t = if (lengthSquared == 0f) 0f else (((px - ax) * dx + (py - ay) * dy) / lengthSquared).coerceIn(0f, 1f)
        return hypot(px - (ax + t * dx), py - (ay + t * dy))
    }

    /** ¿[p] cae sobre [item]? Las bolitas se tocan por su círculo; los trazos, por su grosor más un margen. */
    fun hits(item: TreeItem, p: TreePoint): Boolean = when (item) {
        is TreeItem.Ornament -> distance(TreePoint(item.x, item.y), p) <= ORNAMENT_SIZE / 2
        is TreeItem.Garland -> nearStroke(item.points, p, garlandWidth(item.width) / 2 + ERASE_TOLERANCE)
        is TreeItem.Lights -> nearStroke(item.points, p, LIGHTS_WIDTH / 2 + ERASE_TOLERANCE)
    }

    private fun nearStroke(points: List<TreePoint>, p: TreePoint, radius: Float): Boolean = when (points.size) {
        0 -> false
        1 -> distance(points[0], p) <= radius
        else -> points.zipWithNext().any { (a, b) -> distanceToSegment(p, a, b) <= radius }
    }
}
