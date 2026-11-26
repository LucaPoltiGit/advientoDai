package com.adviento.calendario.model

import com.adviento.calendario.core.constants.FIRST_DAY
import com.adviento.calendario.core.constants.LAST_DAY
import kotlinx.serialization.Serializable

@Serializable
data class AdventCalendar(
    val days: List<AdventDay>,
    val stickerPack: StickerPackInfo = StickerPackInfo(),
) {
    init {
        require(days.map { it.day }.sorted() == (FIRST_DAY..LAST_DAY).toList()) {
            "El calendario debe tener los días $FIRST_DAY a $LAST_DAY, una vez cada uno"
        }
    }

    fun day(number: Int): AdventDay = days.first { it.day == number }
}
