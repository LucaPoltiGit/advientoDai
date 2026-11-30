package com.adviento.calendario.ui.screens.drawing

import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeDayVideoRepository
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.domain.usecase.SaveDrawingNoteUseCase
import com.adviento.calendario.domain.usecase.SetDrawingPhotoUseCase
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
class DrawingViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val progress = FakeProgressRepository().apply {
        progress.value = progressOf(opened = listOf(4), revealed = listOf(3)).let {
            it.with(3, it.day(3).copy(note = "Nota vieja"))
        }
    }

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(day: Int): DrawingViewModel {
        val viewModel = DrawingViewModel(
            day,
            FakeContentRepository(),
            progress,
            SaveDrawingNoteUseCase(progress),
            SetDrawingPhotoUseCase(progress),
            FakeDayVideoRepository(),
        )
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        return viewModel
    }

    private val DrawingViewModel.ready get() = uiState.value as DrawingUiState.Ready

    @Test
    fun `arranca con la nota guardada y la guarda editada`() = runTest(dispatcher) {
        val viewModel = viewModel(3)
        assertEquals("Nota vieja", viewModel.ready.noteDraft)
        assertFalse(viewModel.ready.hasUnsavedNote)
        viewModel.onNoteChanged("Nota nueva")
        assertTrue(viewModel.ready.hasUnsavedNote)
        viewModel.onNoteSaved()
        assertEquals("Nota nueva", progress.progress.value.day(3).note)
        assertFalse(viewModel.ready.hasUnsavedNote)
    }

    @Test
    fun `agrega y quita la foto`() = runTest(dispatcher) {
        val viewModel = viewModel(3)
        viewModel.onPhotoPicked("content://foto/1")
        assertEquals("content://foto/1", viewModel.ready.photoUri)
        viewModel.onPhotoRemoved()
        assertNull(viewModel.ready.photoUri)
    }

    @Test
    fun `un dibujo sin revelar no se muestra`() = runTest(dispatcher) {
        assertEquals(DrawingUiState.NotAvailable(4), viewModel(4).uiState.value)
    }
}
