package com.adviento.calendario.ui.screens.tester

import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.FakeTesterSettingsRepository
import com.adviento.calendario.FakeTreeRepository
import com.adviento.calendario.FakeHouseRepository
import com.adviento.calendario.FakeGameProgressRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.time.ClockDoorAccess
import com.adviento.calendario.domain.time.TesterDoorAccess
import com.adviento.calendario.domain.time.UnlockPolicy
import com.adviento.calendario.domain.usecase.OpenDoorUseCase
import com.adviento.calendario.domain.usecase.DrawVouchersUseCase
import com.adviento.calendario.domain.usecase.SolveHintUseCase
import com.adviento.calendario.domain.usecase.ValidateCodeUseCase
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.TesterSettings
import com.adviento.calendario.ui.components.DoorStatus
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TesterViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val progress = FakeProgressRepository()
    private val settings = FakeTesterSettingsRepository()
    private val content = FakeContentRepository()
    private val clock = FakeClock("2026-11-25T12:00:00")

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): TesterViewModel {
        val policy = UnlockPolicy(2026)
        val access = TesterDoorAccess(settings, ClockDoorAccess(clock, policy), policy)
        val viewModel = TesterViewModel(
            contentRepository = content,
            progressRepository = progress,
            settingsRepository = settings,
            doorAccess = access,
            openDoor = OpenDoorUseCase(progress, access, clock),
            validateCode = ValidateCodeUseCase(progress, clock),
            drawVouchers = DrawVouchersUseCase(progress),
            solveHint = SolveHintUseCase(progress, clock),
            treeRepository = FakeTreeRepository(),
            houseRepository = FakeHouseRepository(),
            gameRepository = FakeGameProgressRepository(),
        )
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val TesterViewModel.ready get() = uiState.value as TesterUiState.Ready

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    @Test
    fun `muestra las 24 puertas bloqueadas antes de diciembre`() = test {
        val state = viewModel().ready
        assertEquals(24, state.doors.size)
        assertTrue(state.doors.all { it.status == DoorStatus.Locked })
    }

    @Test
    fun `simular un dia habilita hasta esa puerta y la selecciona`() = test {
        val viewModel = viewModel()
        viewModel.onSimulatedDayChanged(5)
        assertEquals(5, viewModel.ready.doors.count { it.status == DoorStatus.Available })
        assertEquals(5, viewModel.ready.selected.day.day)
        viewModel.onSimulatedDayChanged(null)
        assertTrue(viewModel.ready.doors.all { it.status == DoorStatus.Locked })
    }

    @Test
    fun `recorre bloqueada, abierta y revelada`() = test {
        val viewModel = viewModel()
        viewModel.onDaySelected(5)
        viewModel.onOpenDoor()
        assertEquals(TesterFeedback.DoorLocked, viewModel.ready.feedback)
        viewModel.onForcedChanged(true)
        viewModel.onOpenDoor()
        assertEquals(TesterFeedback.DoorOpened, viewModel.ready.feedback)
        assertFalse(viewModel.ready.selected.progress.isRevealed)
        viewModel.onCodeChanged("mal")
        viewModel.onCodeSubmitted()
        assertEquals(TesterFeedback.WrongCode, viewModel.ready.feedback)
        viewModel.onCodeChanged("codigo-5")
        viewModel.onCodeSubmitted()
        assertEquals(TesterFeedback.Revealed, viewModel.ready.feedback)
        assertEquals(DoorStatus.Revealed, viewModel.ready.doors[4].status)
        assertEquals("", viewModel.ready.codeInput)
    }

    @Test
    fun `cambiar de dia limpia codigo y mensaje`() = test {
        val viewModel = viewModel()
        viewModel.onOpenDoor()
        viewModel.onCodeChanged("algo")
        viewModel.onDaySelected(8)
        assertEquals("", viewModel.ready.codeInput)
        assertNull(viewModel.ready.feedback)
    }

    @Test
    fun `vuelve a cerrar la caja de vales para tirar otra vez`() = test {
        val viewModel = viewModel()
        viewModel.onSimulatedDayChanged(1)
        viewModel.onOpenDoor()
        DrawVouchersUseCase(progress).invoke(1)
        assertTrue(viewModel.ready.selected.progress.vouchers != null)
        viewModel.onVouchersCleared()
        assertNull(viewModel.ready.selected.progress.vouchers)
    }

    @Test
    fun `resetear borra progreso, simulacion y forzados`() = test {
        val viewModel = viewModel()
        viewModel.onSimulatedDayChanged(3)
        viewModel.onForcedChanged(true)
        viewModel.onOpenDoor()
        viewModel.onReset()
        assertEquals(AdventProgress(), progress.progress.value)
        assertEquals(TesterSettings(), settings.settings.value)
        assertEquals(TesterFeedback.ResetDone, viewModel.ready.feedback)
    }

    @Test
    fun `contenido invalido muestra el motivo`() = test {
        content.result = ContentResult.Invalid("día 3 sin código")
        assertEquals(TesterUiState.ContentError("día 3 sin código"), viewModel().uiState.value)
    }

    @Test
    fun `si no se puede guardar avisa y no se cierra`() = test {
        val viewModel = viewModel()
        viewModel.onSimulatedDayChanged(1)
        progress.failWrites = true
        viewModel.onOpenDoor()
        assertEquals(TesterFeedback.StorageFailed, viewModel.ready.feedback)
    }

    @Test
    fun `el interruptor lleva las pruebas a la app y resetear lo apaga`() = test {
        val viewModel = viewModel()
        viewModel.onUseInAppChanged(true)
        assertTrue(settings.settings.value.useInApp)
        assertTrue(viewModel.ready.useInApp)
        viewModel.onReset()
        assertFalse(settings.settings.value.useInApp)
    }

    @Test
    fun `marca la pista como resuelta y la vuelve a cerrar`() = test {
        val viewModel = viewModel()
        viewModel.onSimulatedDayChanged(1)
        viewModel.onOpenDoor()
        viewModel.onHintSolvedChanged(true)
        assertTrue(viewModel.ready.selected.progress.isHintSolved)
        viewModel.onHintSolvedChanged(false)
        assertFalse(viewModel.ready.selected.progress.isHintSolved)
    }
}
