package com.adviento.calendario.domain.time

import com.adviento.calendario.FakeClock
import java.time.Duration
import java.time.ZoneId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClockDoorAccessTest {
    private val clock = FakeClock("2026-12-04T23:59:59")
    private val access = ClockDoorAccess(clock, UnlockPolicy(2026))

    @Test
    fun `un segundo antes de medianoche sigue bloqueada`() = runTest {
        assertEquals((1..4).toSet(), access.unlockedDays.first())
    }

    @Test
    fun `a las cero en punto se habilita`() = runTest {
        clock.setLocal("2026-12-05T00:00:00")
        assertEquals((1..5).toSet(), access.unlockedDays.first())
    }

    @Test
    fun `cuenta la zona del celular`() = runTest {
        clock.zone = ZoneId.of("Europe/Madrid")
        assertEquals((1..5).toSet(), access.unlockedDays.first())
    }

    @Test
    fun `se actualiza al pasar la medianoche con la app abierta`() = runTest {
        val seen = mutableListOf<Set<Int>>()
        backgroundScope.launch { access.unlockedDays.collect { seen += it } }
        runCurrent()
        clock.instant += Duration.ofSeconds(1)
        advanceTimeBy(1_001)
        assertEquals(listOf((1..4).toSet(), (1..5).toSet()), seen)
    }
}
