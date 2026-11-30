package com.adviento.calendario.model

import com.adviento.calendario.core.constants.FIRST_DAY
import com.adviento.calendario.core.constants.LAST_DAY
import com.adviento.calendario.core.helper.normalizeCode
import kotlinx.serialization.Serializable

/**
 * Un día del calendario. Los stickers y los regalos son físicos y no pasan por la app: el código
 * del día solo revela el dibujo. La frase es opcional (por ahora no se usa).
 */
@Serializable
data class AdventDay(
    val day: Int,
    val code: String,
    val drawing: Drawing,
    val hint: DayHint,
    val phrase: String? = null,
    val easterEggRef: String? = null,
) {
    init {
        require(day in FIRST_DAY..LAST_DAY) { "El día $day está fuera de $FIRST_DAY..$LAST_DAY" }
        require(normalizeCode(code).isNotEmpty()) { "El día $day no tiene código" }
    }
}

@Serializable
data class Drawing(val asset: String, val title: String)
