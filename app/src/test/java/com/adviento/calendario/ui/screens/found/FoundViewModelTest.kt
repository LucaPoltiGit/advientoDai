package com.adviento.calendario.ui.screens.found

import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeEasterEggRepository
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.model.AdventCalendar
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.model.EasterEggState
import com.adviento.calendario.model.PuzzleGame
import com.adviento.calendario.testDay
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FoundViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val eggs = FakeEasterEggRepository()
    private val content = FakeContentRepository()
    private val progress = FakeProgressRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.ready(): FoundUiState.Ready {
        val viewModel = FoundViewModel(eggs, content, progress)
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        return viewModel.uiState.value as FoundUiState.Ready
    }

    @Test
    fun `lista todos los easter eggs y marca los encontrados`() = runTest(dispatcher) {
        eggs.state.value = EasterEggState(found = setOf(EasterEggId.Roma, EasterEggId.Wire))
        val state = ready()
        assertEquals(EasterEggId.entries, state.items.map { it.id })
        assertEquals(2, state.foundCount)
        assertEquals(listOf(EasterEggId.Wire, EasterEggId.Roma), state.items.filter { it.found }.map { it.id })
    }

    @Test
    fun `los juegos son los ahorcados y puzzles de las puertas abiertas, sin adivinanzas`() = runTest(dispatcher) {
        val hangman = DayHint.Hangman("GATO", "Maúlla", "Cama")
        val puzzle = DayHint.Puzzle(PuzzleGame.Simon, 1, "Mueble")
        content.result = ContentResult.Ready(
            AdventCalendar(
                (1..24).map { day ->
                    when (day) {
                        2 -> testDay(day).copy(hint = puzzle)
                        3 -> testDay(day).copy(hint = hangman)
                        5 -> testDay(day).copy(hint = DayHint.Puzzle(PuzzleGame.Memory, 1, "Caja"))
                        else -> testDay(day)
                    }
                },
            ),
        )
        val now = Instant.parse("2026-12-03T10:00:00Z")
        progress.progress.value = AdventProgress(
            mapOf(
                1 to DayProgress(openedAt = now),
                2 to DayProgress(openedAt = now, codeValidatedAt = now),
                3 to DayProgress(openedAt = now),
            ),
        )
        assertEquals(listOf(ReplayGame(2, puzzle, revealed = true), ReplayGame(3, hangman, revealed = false)), ready().games)
    }

    @Test
    fun `si el contenido no se puede leer, los easter eggs siguen y no hay juegos`() = runTest(dispatcher) {
        content.result = ContentResult.Invalid("roto")
        val state = ready()
        assertTrue(state.games.isEmpty())
        assertEquals(EasterEggId.entries.size, state.items.size)
    }
}
