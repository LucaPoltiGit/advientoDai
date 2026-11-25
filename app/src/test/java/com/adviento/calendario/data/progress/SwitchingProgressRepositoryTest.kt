package com.adviento.calendario.data.progress

import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SwitchingProgressRepositoryTest {
    private val real = FakeProgressRepository()
    private val tester = FakeProgressRepository()
    private val useTester = MutableStateFlow(false)
    private val repository = SwitchingProgressRepository(real, tester, useTester)
    private val opened = DayProgress(openedAt = Instant.EPOCH)

    @Test
    fun `con el interruptor apagado escribe y lee el progreso real`() = runTest {
        repository.update { it.with(1, opened) }
        assertEquals(opened, real.progress.value.day(1))
        assertEquals(AdventProgress(), tester.progress.value)
        assertEquals(opened, repository.progress.first().day(1))
    }

    @Test
    fun `con el interruptor prendido nunca toca el progreso real`() = runTest {
        useTester.value = true
        repository.update { it.with(1, opened) }
        repository.reset()
        repository.update { it.with(2, opened) }
        assertEquals(AdventProgress(), real.progress.value)
        assertEquals(opened, repository.progress.first().day(2))
    }
}
