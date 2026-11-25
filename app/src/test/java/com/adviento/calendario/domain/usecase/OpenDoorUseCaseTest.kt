package com.adviento.calendario.domain.usecase

import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeDoorAccess
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.model.AdventProgress
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class OpenDoorUseCaseTest {
    private val progress = FakeProgressRepository()
    private val clock = FakeClock("2026-12-03T12:00:00")
    private val access = FakeDoorAccess(1, 2, 3)
    private val openDoor = OpenDoorUseCase(progress, access, clock)

    @Test
    fun `abre una puerta habilitada sin revelar dibujo ni stickers`() = runTest {
        assertEquals(OpenDoorResult.Opened, openDoor(3))
        val day = progress.progress.value.day(3)
        assertEquals(clock.instant, day.openedAt)
        assertFalse(day.isRevealed)
    }

    @Test
    fun `no abre una puerta bloqueada`() = runTest {
        assertEquals(OpenDoorResult.Locked, openDoor(4))
        assertEquals(AdventProgress(), progress.progress.value)
    }

    @Test
    fun `reabrir conserva la fecha original`() = runTest {
        openDoor(3)
        val original = clock.instant
        clock.instant += Duration.ofHours(1)
        assertEquals(OpenDoorResult.AlreadyOpen, openDoor(3))
        assertEquals(original, progress.progress.value.day(3).openedAt)
    }

    @Test
    fun `una puerta abierta sigue abierta si se atrasa el reloj`() = runTest {
        openDoor(3)
        access.unlockedDays.value = emptySet()
        assertEquals(OpenDoorResult.AlreadyOpen, openDoor(3))
    }
}
