package com.adviento.calendario.domain.time

import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeTesterSettingsRepository
import com.adviento.calendario.model.TesterSettings
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimeUntilUnlockTest {
    private val policy = UnlockPolicy(2026)
    private val clock = FakeClock("2026-12-04T19:47:30")
    private val real = ClockDoorAccess(clock, policy)
    private val settings = FakeTesterSettingsRepository()
    private val tester = TesterDoorAccess(settings, real, policy)

    @Test
    fun `cuenta hasta la medianoche local`() = runTest {
        assertEquals(Duration.ofHours(4).plusMinutes(12).plusSeconds(30), real.timeUntilUnlock(5))
    }

    @Test
    fun `una puerta habilitada no tiene espera`() = runTest {
        assertNull(real.timeUntilUnlock(4))
        clock.setLocal("2026-12-05T00:00:00")
        assertNull(real.timeUntilUnlock(5))
    }

    @Test
    fun `el tester cuenta dias desde el dia simulado`() = runTest {
        settings.settings.value = TesterSettings(simulatedDay = 2)
        assertEquals(Duration.ofDays(3), tester.timeUntilUnlock(5))
        assertNull(tester.timeUntilUnlock(2))
    }

    @Test
    fun `el tester no hace esperar a una puerta forzada`() = runTest {
        settings.settings.value = TesterSettings(simulatedDay = 2, forcedDays = setOf(9))
        assertNull(tester.timeUntilUnlock(9))
    }

    @Test
    fun `sin simular el tester usa el reloj real`() = runTest {
        assertEquals(real.timeUntilUnlock(7), tester.timeUntilUnlock(7))
    }
}
