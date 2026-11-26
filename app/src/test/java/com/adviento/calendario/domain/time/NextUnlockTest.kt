package com.adviento.calendario.domain.time

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NextUnlockTest {
    private val zone = ZoneId.of("America/Argentina/Buenos_Aires")
    private val policy = UnlockPolicy(2026)

    private fun at(local: String): Instant = LocalDateTime.parse(local).atZone(zone).toInstant()

    @Test
    fun `antes de diciembre el proximo aviso es la puerta 1`() =
        assertEquals(UpcomingUnlock(1, at("2026-12-01T00:00:00")), policy.nextUnlock(at("2026-11-25T12:00:00"), zone))

    @Test
    fun `durante el dia apunta a la medianoche siguiente`() =
        assertEquals(UpcomingUnlock(5, at("2026-12-05T00:00:00")), policy.nextUnlock(at("2026-12-04T13:00:00"), zone))

    @Test
    fun `justo a la medianoche ya apunta a la puerta siguiente`() =
        assertEquals(UpcomingUnlock(6, at("2026-12-06T00:00:00")), policy.nextUnlock(at("2026-12-05T00:00:00"), zone))

    @Test
    fun `despues de abrirse la 24 no hay mas avisos`() =
        assertNull(policy.nextUnlock(at("2026-12-24T00:00:00"), zone))

    @Test
    fun `respeta la zona del celular`() {
        val madrid = ZoneId.of("Europe/Madrid")
        val expected = LocalDateTime.parse("2026-12-01T00:00:00").atZone(madrid).toInstant()
        assertEquals(expected, policy.nextUnlock(at("2026-11-25T12:00:00"), madrid)?.at)
    }
}
