package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerScene

/**
 * Nivel del 16. Patio nevado. Saltar pozos y escalones, plataformas, una pared de cajas frágiles y la primera Pelusa.
 */
object Level16 {
    private val rows = listOf(
        "..............................................................................",
        "..............................................................................",
        "..............................................................................",
        "..............................................................................",
        "...................................o..........................................",
        "..................................===...........................o.............",
        "...............................................................===............",
        ".....................................===......F...............................",
        ".......o..............####......===...........F.............BB................",
        "..P..............#########....................F.....S.......BB.......E.....G..",
        "###########..#################...........#####################################",
        "###########..#################...........#####################################",
    )

    private val decorations = listOf(
        Decoration("snowman", x = 1.5f, y = 10f, height = 1.5f),
        Decoration("sign", x = 5.5f, y = 10f, height = 1.1f),
        Decoration("pine", x = 15.5f, y = 10f, height = 2.3f),
        Decoration("bush", x = 20.5f, y = 9f, height = 0.9f),
        Decoration("lamp", x = 28.5f, y = 10f, height = 2.6f),
        Decoration("fence", x = 43.5f, y = 10f, height = 1.0f),
        Decoration("mailbox", x = 50.5f, y = 10f, height = 1.1f),
        Decoration("logs", x = 56.5f, y = 10f, height = 0.55f),
        Decoration("pine", x = 67.5f, y = 10f, height = 1.8f),
        Decoration("sled", x = 71.5f, y = 10f, height = 0.55f, front = true),
        Decoration("lamp", x = 77.5f, y = 10f, height = 2.6f),
    )

    fun build(): PlatformerLevel = PlatformerLevel.parse(rows, decorations, PlatformerScene.Yard)
}
