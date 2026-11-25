package com.adviento.calendario.ui.screens.day

import com.adviento.calendario.FakeAppSettingsRepository
import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeDoorAccess
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.FakeSoundEffects
import com.adviento.calendario.domain.usecase.OpenDoorUseCase
import com.adviento.calendario.domain.usecase.SetVoucherRedeemedUseCase
import com.adviento.calendario.domain.usecase.ValidateCodeUseCase
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.AppSettings
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.sound.SoundEffect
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DayViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val progress = FakeProgressRepository()
    private val clock = FakeClock("2026-12-05T10:00:00")
    private val access = FakeDoorAccess(1, 2, 3, 4, 5)
    private val settings = FakeAppSettingsRepository()
    private val sounds = FakeSoundEffects()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** En los datos de prueba solo el día 5 tiene regalo. */
    private fun TestScope.viewModel(day: Int): DayViewModel {
        val viewModel = DayViewModel(
            day = day,
            contentRepository = FakeContentRepository(),
            progressRepository = progress,
            appSettingsRepository = settings,
            openDoor = OpenDoorUseCase(progress, access, clock),
            validateCode = ValidateCodeUseCase(progress, clock),
            setVoucherRedeemed = SetVoucherRedeemedUseCase(progress, clock),
            soundEffects = sounds,
        )
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val DayViewModel.ready get() = uiState.value as DayUiState.Ready

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    @Test
    fun `entrar abre la puerta con su sonido y muestra pista, frase y vale`() = test {
        val state = viewModel(3).ready
        assertEquals("Pista 3", state.day.hint)
        assertTrue(state.progress.isOpened)
        assertFalse(state.progress.isRevealed)
        assertEquals(listOf(SoundEffect.DoorOpened), sounds.played)
    }

    @Test
    fun `volver a una puerta abierta no repite el sonido`() = test {
        progress.progress.value = AdventProgress().with(3, DayProgress(openedAt = Instant.EPOCH))
        viewModel(3)
        assertEquals(emptyList<SoundEffect>(), sounds.played)
    }

    @Test
    fun `una puerta bloqueada no se abre`() = test {
        assertEquals(DayUiState.Locked(9), viewModel(9).uiState.value)
        assertEquals(AdventProgress(), progress.progress.value)
    }

    @Test
    fun `un codigo incorrecto avisa hasta que se vuelve a escribir`() = test {
        val viewModel = viewModel(3)
        viewModel.onCodeChanged("nop")
        viewModel.onCodeSubmitted()
        assertTrue(viewModel.ready.wrongCode)
        viewModel.onCodeChanged("nope")
        assertFalse(viewModel.ready.wrongCode)
    }

    @Test
    fun `el codigo revela dibujo y stickers con su celebracion`() = test {
        val viewModel = viewModel(3)
        viewModel.onCodeChanged("codigo-3")
        viewModel.onCodeSubmitted()
        assertTrue(viewModel.ready.progress.isRevealed)
        assertEquals(Celebration.Revealed, viewModel.ready.celebration)
        assertEquals("", viewModel.ready.codeInput)
        assertEquals(SoundEffect.CodeRevealed, sounds.played.last())
        viewModel.onCelebrationFinished()
        assertNull(viewModel.ready.celebration)
    }

    @Test
    fun `el mismo codigo festeja el regalo cuando hay`() = test {
        val viewModel = viewModel(5)
        viewModel.onCodeChanged("CODIGO-5")
        viewModel.onCodeSubmitted()
        assertEquals(Celebration.Gift, viewModel.ready.celebration)
        assertEquals(SoundEffect.GiftRevealed, sounds.played.last())
    }

    @Test
    fun `en silencio no suena nada`() = test {
        settings.settings.value = AppSettings(soundEnabled = false)
        val viewModel = viewModel(5)
        viewModel.onCodeChanged("CODIGO-5")
        viewModel.onCodeSubmitted()
        assertEquals(emptyList<SoundEffect>(), sounds.played)
    }

    @Test
    fun `el vale se canjea y vuelve a disponible`() = test {
        val viewModel = viewModel(3)
        viewModel.onVoucherRedeemedChanged(true)
        assertTrue(viewModel.ready.progress.voucherRedeemedAt != null)
        viewModel.onVoucherRedeemedChanged(false)
        assertNull(viewModel.ready.progress.voucherRedeemedAt)
    }

    @Test
    fun `si no se puede guardar lo avisa`() = test {
        val viewModel = viewModel(3)
        progress.failWrites = true
        viewModel.onVoucherRedeemedChanged(true)
        assertTrue(viewModel.ready.saveFailed)
    }
}
