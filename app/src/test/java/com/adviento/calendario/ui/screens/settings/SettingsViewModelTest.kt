package com.adviento.calendario.ui.screens.settings

import com.adviento.calendario.FakeAppSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val settings = FakeAppSettingsRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `arranca prendido a las 00 00 y guarda los cambios`() = runTest(dispatcher) {
        val viewModel = SettingsViewModel(settings)
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        val ready = { viewModel.uiState.value as SettingsUiState.Ready }
        assertTrue(ready().notificationsEnabled)
        assertEquals(0, ready().hour)
        assertEquals(0, ready().minute)

        viewModel.onReminderTimeChanged(hour = 8, minute = 15)
        assertEquals(8 * 60 + 15, settings.settings.value.reminderMinuteOfDay)
        assertEquals(8, ready().hour)
        assertEquals(15, ready().minute)

        viewModel.onNotificationsEnabledChanged(false)
        assertFalse(settings.settings.value.notificationsEnabled)
        assertFalse(ready().notificationsEnabled)
    }
}
