package com.adviento.calendario.ui.screens.calendar

import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeEasterEggRepository
import com.adviento.calendario.domain.eastereggs.ActivateUiiaiUseCase
import com.adviento.calendario.domain.eastereggs.MarkEasterEggFoundUseCase
import com.adviento.calendario.FakeAppSettingsRepository
import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeDoorAccess
import com.adviento.calendario.FakeProgressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarNotificationPromptTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val settings = FakeAppSettingsRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `descartar el aviso y pedir el permiso queda guardado`() = runTest(dispatcher) {
        val viewModel = CalendarViewModel(
            FakeContentRepository(),
            FakeProgressRepository(),
            FakeDoorAccess(),
            settings,
            flowOf(false),
            flowOf(null),
            flowOf(false),
            MarkEasterEggFoundUseCase(FakeEasterEggRepository()),
            ActivateUiiaiUseCase(FakeEasterEggRepository()),
            FakeClock("2026-11-25T12:00:00"),
        )
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        val ready = { viewModel.uiState.value as CalendarUiState.Ready }
        assertFalse(ready().notificationPromptDismissed)
        assertFalse(ready().notificationPermissionAsked)
        viewModel.onNotificationPermissionRequested()
        assertTrue(settings.settings.value.notificationPermissionAsked)
        viewModel.onNotificationPromptDismissed()
        assertTrue(ready().notificationPromptDismissed)
    }
}
