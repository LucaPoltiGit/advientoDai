package com.adviento.calendario.domain.usecase

import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawingMemoryUseCaseTest {
    private val progress = FakeProgressRepository().apply {
        progress.value = AdventProgress()
            .with(1, DayProgress(openedAt = Instant.EPOCH, codeValidatedAt = Instant.EPOCH))
            .with(2, DayProgress(openedAt = Instant.EPOCH))
    }
    private val saveNote = SaveDrawingNoteUseCase(progress)
    private val setPhoto = SetDrawingPhotoUseCase(progress)

    @Test
    fun `guarda la nota sin espacios sobrantes`() = runTest {
        assertTrue(saveNote(1, "  Qué lindo día \n"))
        assertEquals("Qué lindo día", progress.progress.value.day(1).note)
    }

    @Test
    fun `una nota en blanco se borra`() = runTest {
        saveNote(1, "algo")
        saveNote(1, "   ")
        assertNull(progress.progress.value.day(1).note)
    }

    @Test
    fun `sin dibujo revelado no hay nota ni foto`() = runTest {
        assertFalse(saveNote(2, "nota"))
        assertFalse(setPhoto(2, "content://foto"))
        assertEquals(DayProgress(openedAt = Instant.EPOCH), progress.progress.value.day(2))
    }

    @Test
    fun `guarda y quita la foto`() = runTest {
        assertTrue(setPhoto(1, "content://foto/7"))
        assertEquals("content://foto/7", progress.progress.value.day(1).photoUri)
        assertTrue(setPhoto(1, null))
        assertNull(progress.progress.value.day(1).photoUri)
    }
}
