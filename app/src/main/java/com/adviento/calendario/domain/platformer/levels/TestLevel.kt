package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel

/**
 * Nivel de prueba en el patio nevado: caminar, saltar, un pozo, escalones, una torre de cajas
 * frágiles, una caja para subir a la repisa, otra para el botón rojo y la Pelusa antes de la meta.
 */
object TestLevel {
    private val rows = listOf(
        "................................................................",
        "................................................................",
        "................................................................",
        "................................................................",
        "................................................................",
        "................................................................",
        "................................................................",
        "........................F...........#######.....................",
        ".....====.....BB........F...........#######.....................",
        "..P.........B.BB........F....S..C...#######..C..r...R...E..BG...",
        "#################...############################################",
        "#################...############################################",
    )

    private val decorations = listOf(
        Decoration("snowman", x = 0.9f, y = 10f, height = 1.5f),
        Decoration("sign", x = 4.4f, y = 10f, height = 1.1f),
        Decoration("lamp", x = 10.4f, y = 10f, height = 2.6f),
        Decoration("pine", x = 21.2f, y = 10f, height = 2.3f),
        Decoration("sled", x = 22.7f, y = 10f, height = 0.55f, front = true),
        Decoration("bush", x = 27.4f, y = 10f, height = 0.9f),
        Decoration("pine", x = 38.6f, y = 7f, height = 1.8f),
        Decoration("logs", x = 41.6f, y = 7f, height = 0.55f),
        Decoration("fence", x = 44.2f, y = 10f, height = 1f),
        Decoration("mailbox", x = 54.6f, y = 10f, height = 1.1f),
        Decoration("lamp", x = 58.2f, y = 10f, height = 2.6f),
        Decoration("gift", x = 62.7f, y = 10f, height = 0.5f, front = true),
    )

    fun build(): PlatformerLevel = PlatformerLevel.parse(rows, decorations)
}
