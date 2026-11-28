package com.adviento.calendario.domain.eastereggs

import com.adviento.calendario.model.EasterEggId

/**
 * El easter egg que se muestra ahora. [forcedTimes] cuenta las veces que el Tester lo eligió:
 * cada cambio vuelve a armar el personaje desde cero y lleva la vista hasta él.
 */
data class SessionEgg(val id: EasterEggId, val forcedTimes: Int = 0)
