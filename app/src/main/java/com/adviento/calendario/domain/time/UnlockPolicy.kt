package com.adviento.calendario.domain.time

import com.adviento.calendario.core.constants.FIRST_DAY
import com.adviento.calendario.core.constants.LAST_DAY
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.ZoneId

/** La puerta N se habilita el N de diciembre y no vuelve a bloquearse por fecha. */
class UnlockPolicy(private val year: Int) {
    fun dateOf(day: Int): LocalDate = LocalDate.of(year, Month.DECEMBER, day)

    fun unlockedDays(date: LocalDate): Set<Int> =
        (FIRST_DAY..LAST_DAY).filterTo(mutableSetOf()) { !date.isBefore(dateOf(it)) }

    /** Primera puerta que se habilita estrictamente después de [now], o `null` si ya no quedan. */
    fun nextUnlock(now: Instant, zone: ZoneId): UpcomingUnlock? = nextReminder(now, zone, LocalTime.MIDNIGHT)

    /** Próximo aviso: el día N a la hora [time], estrictamente después de [now]. */
    fun nextReminder(now: Instant, zone: ZoneId, time: LocalTime): UpcomingUnlock? =
        (FIRST_DAY..LAST_DAY).asSequence()
            .map { UpcomingUnlock(it, dateOf(it).atTime(time).atZone(zone).toInstant()) }
            .firstOrNull { it.at.isAfter(now) }
}
