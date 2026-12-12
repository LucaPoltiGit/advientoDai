package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerScene

/**
 * Nivel del 18. Patio nevado. Botones y Pelusas: la caja arriba del botón rojo, la Pelusa aturdida empujada al corral
 * azul (la puerta queda abierta), la caja bajada de las frágiles para el alero, la Pelusa que pisa el
 * amarillo al pasar y la Pelusa aturdida como escalón para la moneda del alero alto.
 */
object Level18 {
    private val rows = listOf(
        "............................................................................................",
        "............................................................................................",
        "............................................................................................",
        "............................................................................................",
        "............................................................................................",
        "............................................................................................",
        "............B......................B.....o.............B..........o.........................",
        "......................................C.BBB......................BBB........................",
        "...............o...B..................F.....................................................",
        "..P..C..r...R......B...E...........A..F.....S.B..E.y...Y......E...............E.........G...",
        "############################aa##############################################################",
        "############################################################################################",
    )

    private val decorations = listOf(
        Decoration("snowman", x = 1.5f, y = 10f, height = 1.5f),
        Decoration("fence", x = 16.5f, y = 10f, height = 1.0f),
        Decoration("lamp", x = 30.5f, y = 10f, height = 2.6f),
        Decoration("bush", x = 46.5f, y = 9f, height = 0.9f),
        Decoration("sign", x = 51.5f, y = 10f, height = 1.1f),
        Decoration("pine", x = 62.5f, y = 10f, height = 2.3f),
        Decoration("logs", x = 65.5f, y = 10f, height = 0.55f),
        Decoration("sled", x = 79.5f, y = 10f, height = 0.55f, front = true),
        Decoration("lamp", x = 85.5f, y = 10f, height = 2.6f),
        Decoration("gift", x = 90.5f, y = 10f, height = 0.5f, front = true),
    )

    fun build(): PlatformerLevel = PlatformerLevel.parse(rows, decorations, PlatformerScene.Yard)
}
