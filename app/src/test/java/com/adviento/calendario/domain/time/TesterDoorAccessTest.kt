package com.adviento.calendario.domain.time

import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeTesterSettingsRepository
import com.adviento.calendario.model.TesterSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TesterDoorAccessTest {
    private val settings = FakeTesterSettingsRepository()
    private val policy = UnlockPolicy(2026)
    private val access =
        TesterDoorAccess(settings, ClockDoorAccess(FakeClock("2026-11-25T12:00:00"), policy), policy)

    @Test
    fun `sin simular usa la fecha real`() = runTest {
        assertEquals(emptySet<Int>(), access.unlockedDays.first())
    }

    @Test
    fun `simula cada dia del 1 al 24`() = runTest {
        (1..24).forEach { day ->
            settings.settings.value = TesterSettings(simulatedDay = day)
            assertEquals((1..day).toSet(), access.unlockedDays.first())
        }
    }

    @Test
    fun `forzar habilita solo ese dia extra`() = runTest {
        settings.settings.value = TesterSettings(simulatedDay = 2, forcedDays = setOf(20))
        assertEquals(setOf(1, 2, 20), access.unlockedDays.first())
    }

    @Test
    fun `forzar funciona con la fecha real`() = runTest {
        settings.settings.value = TesterSettings(forcedDays = setOf(9))
        assertEquals(setOf(9), access.unlockedDays.first())
    }
}
