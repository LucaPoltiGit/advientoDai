package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerScene

/**
 * Nivel del 17. Patio nevado. Cajas: empujarlas para subir paredes de 3, romper las frágiles para bajar la caja que está
 * arriba, la torre de 3 frágiles (romper solo la de arriba para llegar a la moneda) y la casita escondida.
 */
object Level17 {
    private val rows = listOf(
        "......................................................................................",
        "......................................................................................",
        "......................................................................................",
        "......................................................................................",
        "........................................o.............................................",
        "............o.........................................................................",
        "......................................................................................",
        "..........#####......C..#####...........F..................BBBBB.........#####........",
        "..........#####......F..#####...........F................##....F.........#####........",
        "..P...C...#####......F..#####.....S.....F.....E..........##.o..F.....C...#####..E..G..",
        "#############################...#####################...##############################",
        "#############################...#####################...##############################",
    )

    private val decorations = listOf(
        Decoration("sign", x = 4.5f, y = 10f, height = 1.1f),
        Decoration("pine", x = 12.5f, y = 7f, height = 2.0f),
        Decoration("bush", x = 17.5f, y = 10f, height = 0.9f),
        Decoration("logs", x = 21.5f, y = 10f, height = 0.55f),
        Decoration("lamp", x = 34.5f, y = 10f, height = 2.6f),
        Decoration("snowman", x = 50.5f, y = 10f, height = 1.5f),
        Decoration("fence", x = 67.5f, y = 10f, height = 1.0f),
        Decoration("gift", x = 75.5f, y = 7f, height = 0.5f, front = true),
        Decoration("mailbox", x = 82.5f, y = 10f, height = 1.1f),
    )

    fun build(): PlatformerLevel = PlatformerLevel.parse(rows, decorations, PlatformerScene.Yard)
}
