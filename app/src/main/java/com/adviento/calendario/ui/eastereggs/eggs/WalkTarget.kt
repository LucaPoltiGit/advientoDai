package com.adviento.calendario.ui.eastereggs.eggs

import kotlin.math.abs
import kotlin.random.Random

/** Un lugar al azar entre [minX] y [maxX] a por lo menos [minDistance] de [from], si entra. */
internal fun walkTarget(from: Float, minX: Float, maxX: Float, minDistance: Float): Float {
    repeat(6) {
        val target = minX + Random.nextFloat() * (maxX - minX)
        if (abs(target - from) >= minDistance) return target
    }
    // Rango chico: hacia la punta más lejana.
    return if (from - minX > maxX - from) minX else maxX
}
