package com.adviento.calendario.domain.minigames

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PianoLessonTest {

    @Test
    fun `la cancion es la que se pidio`() {
        // do fa fa sol fa mi re re re sol sol la sol fa mi do do la la sib la sol fa re do re sol mi fa
        val expected = listOf(0, 5, 5, 7, 5, 4, 2, 2, 2, 7, 7, 9, 7, 5, 4, 0, 0, 9, 9, 10, 9, 7, 5, 2, 0, 2, 7, 4, 5)
        assertEquals(expected, PianoLesson.MerryChristmas.notes)
        assertTrue(expected.all { it in 0..12 })
    }

    @Test
    fun `la tecla correcta avanza y la equivocada no`() {
        val lesson = PianoLesson(listOf(0, 5, 5))
        assertEquals(0, lesson.next)
        assertEquals(lesson, lesson.press(7))
        val second = lesson.press(0)
        assertEquals(5, second.next)
        assertEquals(5, second.press(5).next)
    }

    @Test
    fun `al terminar no hay proxima nota y se puede reiniciar`() {
        val done = PianoLesson(listOf(0, 2)).press(0).press(2)
        assertTrue(done.isFinished)
        assertNull(done.next)
        assertEquals(done, done.press(0))
        assertFalse(done.restart().isFinished)
        assertEquals(0, done.restart().next)
    }
}
