package com.adviento.calendario.domain.platformer.levels

import com.adviento.calendario.domain.platformer.PlatformerLevel

/** Los niveles del juego: uno por día, del 16 al 24. Cada uno tiene 3 monedas. */
object PlatformerLevels {
    const val FIRST_DAY = 16
    const val LAST_DAY = 24
    const val COINS_PER_LEVEL = 3

    val days: IntRange = FIRST_DAY..LAST_DAY

    /** El nivel de [day], o el de prueba si es `null` o no es un día del juego. */
    fun build(day: Int?): PlatformerLevel = when (day) {
        16 -> Level16.build()
        17 -> Level17.build()
        18 -> Level18.build()
        19 -> Level19.build()
        20 -> Level20.build()
        21 -> Level21.build()
        22 -> Level22.build()
        23 -> Level23.build()
        24 -> Level24.build()
        else -> TestLevel.build()
    }
}
