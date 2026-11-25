package com.adviento.calendario.domain.time

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Única entrada de la hora al dominio. */
interface AppClock {
    fun now(): Instant
    fun zone(): ZoneId
    fun today(): LocalDate = now().atZone(zone()).toLocalDate()
}
