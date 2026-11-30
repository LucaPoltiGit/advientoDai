package com.adviento.calendario.ui.screens.calendar

import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeEasterEggRepository
import com.adviento.calendario.domain.eastereggs.ActivateUiiaiUseCase
import com.adviento.calendario.domain.eastereggs.MarkEasterEggFoundUseCase
import com.adviento.calendario.FakeAppSettingsRepository
import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeDoorAccess
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.sound.AppSound
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.DoorStatus
import java.time.Duration
import java.time.Instant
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val progress = FakeProgressRepository()
    private val access = FakeDoorAccess(1, 2)
    private val settings = FakeAppSettingsRepository()
    private val content = FakeContentRepository()
    private val usingTester = MutableStateFlow(false)
    private val played = mutableListOf<SoundEffect>()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): CalendarViewModel {
        val viewModel = CalendarViewModel(
            content,
            progress,
            access,
            settings,
            usingTester,
            flowOf(null),
            flowOf(false),
            MarkEasterEggFoundUseCase(FakeEasterEggRepository()),
            ActivateUiiaiUseCase(FakeEasterEggRepository()),
            FakeClock("2026-11-25T12:00:00"),
            AppSound { if (settings.settings.value.soundEnabled) played += it },
        )
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val CalendarViewModel.ready get() = uiState.value as CalendarUiState.Ready

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    @Test
    fun `cada puerta muestra su estado`() = test {
        progress.progress.value = AdventProgress().with(1, DayProgress(openedAt = Instant.EPOCH))
        val doors = viewModel().ready.doors
        assertEquals(24, doors.size)
        assertEquals(listOf(DoorStatus.Opened, DoorStatus.Available, DoorStatus.Locked), doors.take(3).map { it.status })
    }

    @Test
    fun `una puerta lejana avisa la fecha`() = test {
        val viewModel = viewModel()
        viewModel.onLockedDoorClick(7)
        assertEquals(LockedNotice.OnDate(7), viewModel.ready.lockedNotice)
        viewModel.onNoticeDismissed()
        assertNull(viewModel.ready.lockedNotice)
    }

    @Test
    fun `la puerta de manana cuenta horas y minutos hacia arriba`() = test {
        access.waits = mapOf(3 to Duration.ofHours(4).plusMinutes(12).plusSeconds(30))
        val viewModel = viewModel()
        viewModel.onLockedDoorClick(3)
        assertEquals(LockedNotice.InTime(3, hours = 4, minutes = 13), viewModel.ready.lockedNotice)
    }

    @Test
    fun `casi un dia completo se avisa con la fecha`() = test {
        access.waits = mapOf(3 to Duration.ofHours(23).plusMinutes(59).plusSeconds(30))
        val viewModel = viewModel()
        viewModel.onLockedDoorClick(3)
        assertEquals(LockedNotice.OnDate(3), viewModel.ready.lockedNotice)
    }

    @Test
    fun `una puerta que ya se habilito no muestra aviso`() = test {
        val viewModel = viewModel()
        viewModel.onLockedDoorClick(2)
        assertNull(viewModel.ready.lockedNotice)
    }

    @Test
    fun `el silencio se guarda`() = test {
        val viewModel = viewModel()
        assertTrue(viewModel.ready.soundEnabled)
        viewModel.onSoundToggled()
        assertFalse(settings.settings.value.soundEnabled)
        assertFalse(viewModel.ready.soundEnabled)
    }

    @Test
    fun `avisa cuando muestra los datos del tester`() = test {
        val viewModel = viewModel()
        assertFalse(viewModel.ready.usingTesterData)
        usingTester.value = true
        assertTrue(viewModel.ready.usingTesterData)
    }

    @Test
    fun `contenido invalido muestra el motivo`() = test {
        content.result = ContentResult.Invalid("roto")
        assertEquals(CalendarUiState.ContentError("roto"), viewModel().uiState.value)
    }

    @Test
    fun `cada toque de puerta tiene su sonido`() = test {
        val viewModel = viewModel()
        viewModel.onDoorOpening()
        viewModel.onLockedDoorClick(7)
        assertEquals(listOf(SoundEffect.DoorFlap, SoundEffect.LockedKnock), played)
        viewModel.onLockedDoorClick(7)
        viewModel.onLockedDoorClick(7)
        assertEquals(SoundEffect.Boing, played.last())
    }

    @Test
    fun `prender el sonido avisa y apagarlo no`() = test {
        val viewModel = viewModel()
        viewModel.onSoundToggled()
        assertEquals(emptyList<SoundEffect>(), played)
        viewModel.onSoundToggled()
        assertEquals(listOf(SoundEffect.SoundOn), played)
    }
}
