package com.adviento.calendario.ui.screens.calendar

import com.adviento.calendario.FakeAppSettingsRepository
import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeDoorAccess
import com.adviento.calendario.FakeEasterEggRepository
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.domain.eastereggs.MarkEasterEggFoundUseCase
import com.adviento.calendario.model.EasterEggId
import java.time.Duration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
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
class CalendarEasterEggTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val eggs = FakeEasterEggRepository()
    private val clock = FakeClock("2026-11-25T12:00:00")
    private val sessionEgg = MutableStateFlow<EasterEggId?>(EasterEggId.BlackCat)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): CalendarViewModel {
        val viewModel = CalendarViewModel(
            FakeContentRepository(),
            FakeProgressRepository(),
            FakeDoorAccess(),
            FakeAppSettingsRepository(),
            flowOf(false),
            sessionEgg,
            MarkEasterEggFoundUseCase(eggs),
            clock,
        )
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val CalendarViewModel.ready get() = uiState.value as CalendarUiState.Ready

    @Test
    fun `muestra el easter egg de la sesion y lo marca encontrado`() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertEquals(EasterEggId.BlackCat, viewModel.ready.easterEgg)
        viewModel.onEasterEggFound(EasterEggId.BlackCat)
        assertEquals(setOf(EasterEggId.BlackCat), eggs.state.value.found)
    }

    @Test
    fun `tres toques seguidos en una puerta bloqueada piden paciencia`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onLockedDoorClick(7)
        assertEquals(LockedNotice.OnDate(7), viewModel.ready.lockedNotice)
        clock.instant += Duration.ofMillis(500)
        viewModel.onLockedDoorClick(7)
        clock.instant += Duration.ofMillis(500)
        viewModel.onLockedDoorClick(7)
        val notice = viewModel.ready.lockedNotice
        assertTrue("$notice", notice is LockedNotice.Impatient && notice.day == 7)
        assertTrue(EasterEggId.ImpatientDoor in eggs.state.value.found)
    }
}
