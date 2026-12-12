package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerScene

/**
 * Nivel del 21. Depósito. Todo junto: caja desde la repisa al botón, la Pelusa aturdida como escalón (no hay cajas), la
 * torre de 4 frágiles (romper exactamente 2), el corral rojo, estanterías y la pila de dos cajas.
 */
object Level21 {
    private val rows = listOf(
        "..............................................................................................................",
        "..............................................................................................................",
        ".....................................................................o........................................",
        ".......................................o............................===.......................................",
        "..............................................................................................................",
        "................................................................===...........................................",
        "....................B..................F................B..........................#####......................",
        ".............C...............###.......F....................===..................C.#####...........F..........",
        ".......o..#####..............###.......F.......................................###.#####...........F..........",
        "..P.......#####y....Y....E...###.S.....F...B..E.........R..C.....E...........S.###C#####....E...E..F......G...",
        "##################################################rr######################...#################################",
        "##########################################################################...#################################",
    )

    private val decorations = listOf(
        Decoration("plant", x = 4.5f, y = 10f, height = 1.1f),
        Decoration("tape", x = 9.5f, y = 10f, height = 0.3f, front = true),
        Decoration("dolly", x = 23.5f, y = 10f, height = 1.3f),
        Decoration("sign", x = 40.5f, y = 10f, height = 1.0f),
        Decoration("boxes", x = 56.5f, y = 10f, height = 1.6f),
        Decoration("open_box", x = 62.5f, y = 10f, height = 0.8f),
        Decoration("broom", x = 78.5f, y = 10f, height = 1.4f),
        Decoration("covered_chair", x = 81.5f, y = 8f, height = 1.3f),
        Decoration("mattress", x = 92.5f, y = 10f, height = 1.8f),
        Decoration("cone", x = 98.5f, y = 10f, height = 0.7f, front = true),
        Decoration("boxes", x = 103.5f, y = 10f, height = 1.6f),
    )

    fun build(): PlatformerLevel = PlatformerLevel.parse(rows, decorations, PlatformerScene.Warehouse)
}
