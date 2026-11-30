package com.adviento.calendario.domain.usecase

import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SolveHintUseCaseTest {
    private val clock = FakeClock("2026-12-03T10:00")
    private val progress = FakeProgressRepository()
    private val solveHint = SolveHintUseCase(progress, clock)

    @Test
    fun `con la puerta cerrada no se resuelve`() = runTest {
        assertFalse(solveHint(3))
        assertNull(progress.progress.value.day(3).hintSolvedAt)
    }

    @Test
    fun `se resuelve una vez y no pisa la fecha`() = runTest {
        progress.progress.value = AdventProgress().with(3, DayProgress(openedAt = Instant.EPOCH))
        assertTrue(solveHint(3))
        val first = progress.progress.value.day(3).hintSolvedAt
        assertEquals(clock.now(), first)
        clock.setLocal("2026-12-04T10:00")
        assertFalse(solveHint(3))
        assertEquals(first, progress.progress.value.day(3).hintSolvedAt)
    }

    @Test
    fun `el tester la puede volver a cerrar`() = runTest {
        progress.progress.value = AdventProgress().with(3, DayProgress(openedAt = Instant.EPOCH))
        solveHint(3)
        solveHint.clear(3)
        assertFalse(progress.progress.value.day(3).isHintSolved)
        assertTrue(progress.progress.value.day(3).isOpened)
    }
}
