package com.adviento.calendario

import com.adviento.calendario.domain.time.AppClock
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class FakeClock(
    local: String,
    var zone: ZoneId = ZoneId.of("America/Argentina/Buenos_Aires"),
) : AppClock {
    var instant: Instant = LocalDateTime.parse(local).atZone(zone).toInstant()

    override fun now(): Instant = instant
    override fun zone(): ZoneId = zone

    fun setLocal(local: String) {
        instant = LocalDateTime.parse(local).atZone(zone).toInstant()
    }
}
