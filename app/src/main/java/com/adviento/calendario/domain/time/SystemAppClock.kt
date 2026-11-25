package com.adviento.calendario.domain.time

import java.time.Instant
import java.time.ZoneId

class SystemAppClock : AppClock {
    override fun now(): Instant = Instant.now()
    override fun zone(): ZoneId = ZoneId.systemDefault()
}
