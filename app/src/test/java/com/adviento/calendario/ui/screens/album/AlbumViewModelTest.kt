package com.adviento.calendario.ui.screens.album

import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.ui.screens.progressOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AlbumViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val progress = FakeProgressRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `muestra solo los dibujos revelados, en orden, con nota y foto`() = runTest(dispatcher) {
        progress.progress.value = progressOf(opened = listOf(4), revealed = listOf(7, 2)).let {
            it.with(7, it.day(7).copy(note = "hola", photoUri = "content://x"))
        }
        val viewModel = AlbumViewModel(FakeContentRepository(), progress)
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        val state = viewModel.uiState.value as AlbumUiState.Ready
        assertEquals(listOf(2, 7), state.drawings.map { it.day })
        assertEquals("Dibujo 2", state.drawings.first().title)
        assertEquals(listOf(false, true), state.drawings.map { it.hasNote })
        assertEquals(listOf(false, true), state.drawings.map { it.hasPhoto })
    }
}
