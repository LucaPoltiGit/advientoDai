package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.Decoration
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerScene

/**
 * Nivel del 20. Depósito. Corrales: la Pelusa del corral abre la puerta amarilla cada tanto, la de la repisa se tira al
 * corral azul, la caja que cae sobre el botón rojo abre dos puertas.
 */
object Level20 {
    private val rows = listOf(
        "........................................................................................................",
        "........................................................................................................",
        "........................................................................................................",
        "........................................................................................................",
        ".....................................................................o..................................",
        "....................................................................===.................................",
        ".................B...................B.........B.......B................................................",
        "...........................E..............C.....................###.................FF..................",
        "......o.................#######...........F.....................###.................FF..................",
        "..P..............Y...S..#######......A....r....R...E...R....C...###........E....E...FF..S...........G...",
        "##########oEy##################aa##########################################################...##########",
        "###########################################################################################...##########",
    )

    private val decorations = listOf(
        Decoration("boxes", x = 4.5f, y = 10f, height = 1.6f),
        Decoration("cone", x = 14.5f, y = 10f, height = 0.7f, front = true),
        Decoration("sign", x = 19.5f, y = 10f, height = 1.0f),
        Decoration("broom", x = 33.5f, y = 10f, height = 1.4f),
        Decoration("dolly", x = 40.5f, y = 10f, height = 1.3f),
        Decoration("trash_bag", x = 50.5f, y = 10f, height = 0.8f),
        Decoration("mattress", x = 57.5f, y = 10f, height = 1.8f),
        Decoration("covered_chair", x = 73.5f, y = 10f, height = 1.3f),
        Decoration("tape", x = 78.5f, y = 10f, height = 0.3f, front = true),
        Decoration("plant", x = 87.5f, y = 10f, height = 1.1f),
        Decoration("boxes", x = 97.5f, y = 10f, height = 1.6f),
    )

    fun build(): PlatformerLevel = PlatformerLevel.parse(rows, decorations, PlatformerScene.Warehouse)
}
