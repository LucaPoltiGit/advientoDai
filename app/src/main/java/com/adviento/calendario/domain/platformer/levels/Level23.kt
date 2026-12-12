package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerScene

/**
 * Nivel del 23. Techos de noche. Subir de la vereda al edificio alto por guirnaldas en zigzag, la puerta roja arriba y
 * cruzar a los otros techos. Más alto que los demás: la cámara sube.
 */
object Level23 {
    private val rows = listOf(
        "................................................................................",
        "................................................................................",
        "..................................B.............................................",
        "......................................o.........................................",
        ".....................................===........................................",
        "...........................C..r...R.S...........................................",
        "........................#################.........F...................E.....G...",
        "..................====..#################.........F...........##################",
        "..............o.........#################.........F....E......##################",
        ".............===........#################...###############...##################",
        "........................#################.o.###############...##################",
        "..................===...#################.=.###############...##################",
        ".....................E..#################...###############...##################",
        "..........###############################...###############...##################",
        "..........###############################...###############...##################",
        "..P...C...###############################...###############...##################",
        "#########################################...###############...##################",
        "#########################################...###############...##################",
    )

    private val decorations = listOf(
        Decoration("street_lamp", x = 4.5f, y = 16f, height = 2.4f),
        Decoration("dove", x = 12.5f, y = 13f, height = 0.7f),
        Decoration("balcony", x = 16.5f, y = 13f, height = 1.2f),
        Decoration("antenna", x = 26.5f, y = 6f, height = 2.2f),
        Decoration("water_tank", x = 39.5f, y = 6f, height = 2.8f),
        Decoration("chimney", x = 46.5f, y = 9f, height = 1.6f),
        Decoration("santa", x = 52.5f, y = 9f, height = 1.4f),
        Decoration("xmas_tree", x = 65.5f, y = 7f, height = 1.8f),
        Decoration("star", x = 74.5f, y = 7f, height = 1.2f),
        Decoration("gift", x = 79.5f, y = 7f, height = 0.6f, front = true),
    )

    fun build(): PlatformerLevel = PlatformerLevel.parse(rows, decorations, PlatformerScene.Rooftops)
}
