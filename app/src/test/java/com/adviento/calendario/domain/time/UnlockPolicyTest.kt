package com.adviento.calendario.domain.time

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class UnlockPolicyTest {
    private val policy = UnlockPolicy(2026)

    private fun unlocked(date: String) = policy.unlockedDays(LocalDate.parse(date))

    @Test
    fun `antes de diciembre no hay puertas`() = assertEquals(emptySet<Int>(), unlocked("2026-11-30"))

    @Test
    fun `el primero abre solo la uno`() = assertEquals(setOf(1), unlocked("2026-12-01"))

    @Test
    fun `las atrasadas quedan abiertas`() = assertEquals((1..10).toSet(), unlocked("2026-12-10"))

    @Test
    fun `el 24 abre todas`() = assertEquals((1..24).toSet(), unlocked("2026-12-24"))

    @Test
    fun `siguen abiertas despues del 24 y al anio siguiente`() {
        assertEquals((1..24).toSet(), unlocked("2026-12-25"))
        assertEquals((1..24).toSet(), unlocked("2027-01-01"))
    }

    @Test
    fun `diciembre del anio anterior no abre nada`() = assertEquals(emptySet<Int>(), unlocked("2025-12-24"))

    @Test
    fun `la fecha de la puerta es su dia de diciembre`() =
        assertEquals(LocalDate.of(2026, 12, 7), policy.dateOf(7))
}
