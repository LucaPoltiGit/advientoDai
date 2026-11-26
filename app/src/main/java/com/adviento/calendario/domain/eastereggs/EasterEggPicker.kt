package com.adviento.calendario.domain.eastereggs

import com.adviento.calendario.model.EasterEggId
import kotlin.random.Random

object EasterEggPicker {
    /** Uno al azar entre los del sorteo, distinto de [previous]. */
    fun pick(previous: EasterEggId?, random: Random): EasterEggId =
        (EasterEggId.sessionEggs - setOfNotNull(previous)).random(random)
}
