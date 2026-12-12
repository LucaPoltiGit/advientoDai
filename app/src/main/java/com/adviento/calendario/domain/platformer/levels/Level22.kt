package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerScene

/**
 * Nivel del 22. Techos de noche. Saltar entre techos a distintas alturas, chimeneas, guirnaldas para cruzar y Pelusas.
 */
object Level22 {
    private val rows = listOf(
        "....................................................................................................",
        "....................................................................................................",
        "....................................................................................................",
        "....................................................................................................",
        "....................................................................................................",
        ".....................................o...................................o..........................",
        "....................................===..........F..................................................",
        ".......................B.........................F..................................................",
        ".......................B..E......===.........S...F..E......................................B........",
        ".......o...B.....############...........==.#############.......BB.......===....S....E...E..B....G...",
        "..P........B.....############..########....#############.......BB..E........########################",
        "###############..############..########....#############...############.....########################",
        "###############..############..########....#############...############.....########################",
    )

    private val decorations = listOf(
        Decoration("antenna", x = 4.5f, y = 11f, height = 2.2f),
        Decoration("dove", x = 13.5f, y = 11f, height = 0.7f),
        Decoration("water_tank", x = 20.5f, y = 9f, height = 2.8f),
        Decoration("santa", x = 33.5f, y = 10f, height = 1.4f),
        Decoration("street_lamp", x = 47.5f, y = 9f, height = 2.4f),
        Decoration("balcony", x = 54.5f, y = 9f, height = 1.2f),
        Decoration("chimney", x = 61.5f, y = 11f, height = 1.6f),
        Decoration("xmas_tree", x = 69.5f, y = 11f, height = 1.8f),
        Decoration("sign", x = 81.5f, y = 10f, height = 1.2f),
        Decoration("antenna", x = 90.5f, y = 10f, height = 2.2f),
        Decoration("gift", x = 99.5f, y = 10f, height = 0.6f, front = true),
    )

    fun build(): PlatformerLevel = PlatformerLevel.parse(rows, decorations, PlatformerScene.Rooftops)
}
