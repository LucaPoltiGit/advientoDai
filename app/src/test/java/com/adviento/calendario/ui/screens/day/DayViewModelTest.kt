package com.adviento.calendario.ui.screens.day

import com.adviento.calendario.FakeAppSettingsRepository
import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeDoorAccess
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.FakeDayVideoRepository
import com.adviento.calendario.FakeSoundEffects
import com.adviento.calendario.domain.usecase.OpenDoorUseCase
import com.adviento.calendario.domain.usecase.DrawVouchersUseCase
import com.adviento.calendario.domain.usecase.SolveHintUseCase
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.domain.usecase.ValidateCodeUseCase
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.AppSettings
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.domain.repository.VideoState
import com.adviento.calendario.sound.SoundEffect
import java.time.Instant
import kotlin.random.Random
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
    private val videos = FakeDayVideoRepository()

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
            drawVouchers = DrawVouchersUseCase(progress, Random(7)),
            solveHint = SolveHintUseCase(progress, clock),
            soundEffects = sounds,
            dayVideos = videos,
        )
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val DayViewModel.ready get() = uiState.value as DayUiState.Ready

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    @Test
    fun `entrar abre la puerta con su sonido y muestra pista, frase y vale`() = test {
        val state = viewModel(3).ready
        assertEquals("Pista 3", (state.day.hint as DayHint.Riddle).verses)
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
    fun `el codigo revela el dibujo con su celebracion`() = test {
        val viewModel = viewModel(3)
        viewModel.onCodeChanged("codigo-3")
        viewModel.onCodeSubmitted()
        assertTrue(viewModel.ready.progress.isRevealed)
        assertTrue(viewModel.ready.celebrating)
        assertEquals("", viewModel.ready.codeInput)
        assertEquals(SoundEffect.CodeRevealed, sounds.played.last())
        viewModel.onCelebrationFinished()
        assertFalse(viewModel.ready.celebrating)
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
    fun `la caja hace girar la ruleta y guarda los vales del dia`() = test {
        val viewModel = viewModel(3)
        assertNull(viewModel.ready.progress.vouchers)
        viewModel.onVoucherBoxOpened()
        assertTrue(viewModel.ready.vouchersSpinning)
        assertEquals(SoundEffect.BoxOpened, sounds.played.last())
        val won = viewModel.ready.progress.vouchers.orEmpty()
        assertTrue("$won", won.size in 1..3)
        viewModel.onVoucherBoxOpened()
        assertEquals(won, viewModel.ready.progress.vouchers)
    }

    @Test
    fun `si no se puede guardar lo avisa`() = test {
        val viewModel = viewModel(3)
        progress.failWrites = true
        viewModel.onVoucherBoxOpened()
        assertTrue(viewModel.ready.saveFailed)
        assertFalse(viewModel.ready.vouchersSpinning)
    }

    @Test
    fun `resolver la pista la guarda y suena una sola vez`() = test {
        val viewModel = viewModel(3)
        assertFalse(viewModel.ready.progress.isHintSolved)
        viewModel.onHintSolved()
        viewModel.onHintSolved()
        assertTrue(viewModel.ready.progress.isHintSolved)
        assertEquals(1, sounds.played.count { it == SoundEffect.HintSolved })
    }

    @Test
    fun `los sonidos de los minijuegos respetan el silencio`() = test {
        val viewModel = viewModel(3)
        viewModel.onGameSound(SoundEffect.Tone2)
        settings.settings.value = AppSettings(soundEnabled = false)
        viewModel.onGameSound(SoundEffect.Tone3)
        assertEquals(listOf(SoundEffect.DoorOpened, SoundEffect.Tone2), sounds.played)
    }

    @Test
    fun `un codigo incorrecto suena distinto`() = test {
        val viewModel = viewModel(5)
        viewModel.onCodeChanged("OTRO")
        viewModel.onCodeSubmitted()
        assertTrue(viewModel.ready.wrongCode)
        assertEquals(SoundEffect.WrongCode, sounds.played.last())
    }

    @Test
    fun `el video se pide, se muestra y se cierra`() = test {
        videos.states = mapOf(5 to listOf(VideoState.Downloading(0.5f), VideoState.Ready("/videos/dia_05.mp4")))
        val viewModel = viewModel(5)
        assertNull(viewModel.ready.video)
        viewModel.onPlayVideo()
        assertEquals(VideoState.Ready("/videos/dia_05.mp4"), viewModel.ready.video)
        viewModel.onVideoClosed()
        assertNull(viewModel.ready.video)
    }

    @Test
    fun `avisa si el video todavia no esta`() = test {
        val viewModel = viewModel(5)
        viewModel.onPlayVideo()
        assertEquals(VideoState.NotYet, viewModel.ready.video)
    }

    @Test
    fun `recargar el video lo vuelve a bajar y lo muestra`() = test {
        videos.states = mapOf(5 to listOf(VideoState.Downloading(null), VideoState.Ready("/videos/dia_05.mp4")))
        val viewModel = viewModel(5)
        viewModel.onReloadVideo()
        assertEquals(listOf(5), videos.refreshed)
        assertEquals(VideoState.Ready("/videos/dia_05.mp4"), viewModel.ready.video)
    }
}
