package com.adviento.calendario.domain.time

import com.adviento.calendario.core.constants.FIRST_DAY
import com.adviento.calendario.core.constants.LAST_DAY
import java.time.LocalDate
import java.time.Month

/** La puerta N se habilita el N de diciembre y no vuelve a bloquearse por fecha. */
class UnlockPolicy(private val year: Int) {
    fun dateOf(day: Int): LocalDate = LocalDate.of(year, Month.DECEMBER, day)

    fun unlockedDays(date: LocalDate): Set<Int> =
        (FIRST_DAY..LAST_DAY).filterTo(mutableSetOf()) { !date.isBefore(dateOf(it)) }
}
