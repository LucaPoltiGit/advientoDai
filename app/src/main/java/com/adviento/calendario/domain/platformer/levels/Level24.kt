package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerScene

/**
 * Nivel del 24. Nochebuena. El último: corral con la Pelusa, caja desde la repisa, la torre de 4 frágiles, el pozo con la
 * moneda en el aire, la Pelusa como escalón al techo final y la caja que cae sobre el botón rojo.
 */
object Level24 {
    private val rows = listOf(
        "........................................................................................................................",
        "........................................................................................................................",
        "........................................................................................................................",
        "..................................................................................o.............................B.......",
        "....................................................................o.......................................C...........",
        "...................................................................===...o..................................F...........",
        ".............................................B..............B.....................F....................E....r...R...G...",
        ".......................................................C........########..........F.............########################",
        ".............................B......................####........########..........F.............########################",
        ".............................B...E...........Y..S...####.a..A.C.########.....S....F....E...E....########################",
        ".......................###############.Ey###############################...#############################################",
        "..P....................#################################################...#############################################",
        "#####################..#################################################...#############################################",
        "#####################..#################################################...#############################################",
    )

    private val decorations = listOf(
        Decoration("xmas_tree", x = 4.5f, y = 12f, height = 1.8f),
        Decoration("gift", x = 8.5f, y = 12f, height = 0.6f, front = true),
        Decoration("santa", x = 26.5f, y = 10f, height = 1.4f),
        Decoration("street_lamp", x = 35.5f, y = 10f, height = 2.4f),
        Decoration("chimney", x = 49.5f, y = 10f, height = 1.6f),
        Decoration("antenna", x = 66.5f, y = 7f, height = 2.2f),
        Decoration("balcony", x = 79.5f, y = 10f, height = 1.2f),
        Decoration("water_tank", x = 84.5f, y = 10f, height = 2.8f),
        Decoration("dove", x = 99.5f, y = 7f, height = 0.7f),
        Decoration("star", x = 114.5f, y = 7f, height = 1.2f),
        Decoration("xmas_tree", x = 118.5f, y = 7f, height = 1.8f),
        Decoration("gift", x = 119.5f, y = 7f, height = 0.6f, front = true),
    )

    fun build(): PlatformerLevel = PlatformerLevel.parse(rows, decorations, PlatformerScene.Rooftops)
}
