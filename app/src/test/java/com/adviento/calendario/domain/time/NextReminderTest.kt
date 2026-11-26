package com.adviento.calendario.domain.time

import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NextReminderTest {
    private val zone = ZoneId.of("America/Argentina/Buenos_Aires")
    private val policy = UnlockPolicy(2026)
    private val eight = LocalTime.of(8, 0)

    private fun at(local: String): Instant = LocalDateTime.parse(local).atZone(zone).toInstant()

    @Test
    fun `a las 8 avisa la puerta 1 el primero de diciembre`() =
        assertEquals(UpcomingUnlock(1, at("2026-12-01T08:00:00")), policy.nextReminder(at("2026-11-25T12:00:00"), zone, eight))

    @Test
    fun `de madrugada todavia falta el aviso de la puerta del dia`() =
        assertEquals(UpcomingUnlock(5, at("2026-12-05T08:00:00")), policy.nextReminder(at("2026-12-05T07:00:00"), zone, eight))

    @Test
    fun `pasada la hora apunta a la puerta de manana`() =
        assertEquals(UpcomingUnlock(6, at("2026-12-06T08:00:00")), policy.nextReminder(at("2026-12-05T09:00:00"), zone, eight))

    @Test
    fun `despues del ultimo aviso no queda ninguno`() =
        assertNull(policy.nextReminder(at("2026-12-24T09:00:00"), zone, eight))

    @Test
    fun `a medianoche coincide con la apertura`() = assertEquals(
        policy.nextUnlock(at("2026-12-04T13:00:00"), zone),
        policy.nextReminder(at("2026-12-04T13:00:00"), zone, LocalTime.MIDNIGHT),
    )
}
