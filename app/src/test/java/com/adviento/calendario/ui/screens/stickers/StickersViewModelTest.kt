package com.adviento.calendario.ui.screens.stickers

import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.stickers.StickerFileInfo
import com.adviento.calendario.stickers.StickerInspector
import com.adviento.calendario.stickers.StickerProblem
import com.adviento.calendario.ui.screens.progressOf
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
class StickersViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val progress = FakeProgressRepository()

    /** Todos los archivos están bien salvo los que se agreguen a [broken]. */
    private val broken = mutableSetOf<String>()
    private val inspector = StickerInspector { path ->
        when {
            path in broken -> StickerFileInfo(path, exists = false, 0, 0, 0, null)
            path.endsWith(".png") -> StickerFileInfo(path, true, 96, 96, 10_000, "image/png")
            else -> StickerFileInfo(path, true, 512, 512, 50_000, "image/webp")
        }
    }

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(installed: Boolean = true): StickersViewModel {
        val viewModel = StickersViewModel(FakeContentRepository(), progress, inspector, whatsAppInstalled = { installed })
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val StickersViewModel.ready get() = uiState.value as StickersUiState.Ready

    @Test
    fun `junta los stickers revelados y arma el pack`() = runTest(dispatcher) {
        progress.progress.value = progressOf(opened = listOf(9), revealed = listOf(1, 2, 3))
        val state = viewModel().ready
        assertEquals(listOf(1, 2, 3), state.collected.map { it.day })
        assertTrue(state.packs.single().isReady)
    }

    @Test
    fun `un pack incompleto no se puede agregar`() = runTest(dispatcher) {
        progress.progress.value = progressOf(revealed = listOf(1, 2))
        val viewModel = viewModel()
        assertEquals(1, viewModel.ready.packs.single().missingForMinimum)
        viewModel.onAddPack(viewModel.ready.packs.single().id)
        assertNull(viewModel.ready.addRequest)
    }

    @Test
    fun `un archivo con problemas bloquea el pack y se informa`() = runTest(dispatcher) {
        broken += "stickers/2.webp"
        progress.progress.value = progressOf(revealed = listOf(1, 2, 3))
        val pack = viewModel().ready.packs.single()
        assertEquals(listOf(StickerProblem.Missing("stickers/2.webp")), pack.problems)
        assertFalse(pack.isReady)
    }

    @Test
    fun `agregar un pack listo pide abrir WhatsApp una vez`() = runTest(dispatcher) {
        progress.progress.value = progressOf(revealed = listOf(1, 2, 3))
        val viewModel = viewModel()
        viewModel.onAddPack(viewModel.ready.packs.single().id)
        assertEquals(viewModel.ready.packs.single().id, viewModel.ready.addRequest?.packId)
        viewModel.onAddRequestHandled()
        assertNull(viewModel.ready.addRequest)
        viewModel.onAddResult(StickersMessage.Added)
        assertEquals(StickersMessage.Added, viewModel.ready.message)
    }

    @Test
    fun `sin WhatsApp no pide abrirlo`() = runTest(dispatcher) {
        progress.progress.value = progressOf(revealed = listOf(1, 2, 3))
        val viewModel = viewModel(installed = false)
        assertFalse(viewModel.ready.whatsAppInstalled)
        viewModel.onAddPack(viewModel.ready.packs.single().id)
        assertNull(viewModel.ready.addRequest)
    }
}
