package com.adviento.calendario.sound

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SilentClipSessionTest {
    @Test
    fun `sin archivo dura lo previsto para que la animacion no cambie`() = runTest {
        val session = SilentClipSession(EggClip.Melancolico.fallbackMillis)
        assertEquals(6_000, session.durationMillis)
        var ended = false
        launch {
            session.awaitEnd()
            ended = true
        }
        advanceTimeBy(5_999)
        runCurrent()
        assertFalse(ended)
        advanceTimeBy(2)
        runCurrent()
        assertTrue(ended)
    }

    @Test
    fun `cortarlo termina antes de tiempo`() = runTest {
        val session = SilentClipSession(EggClip.Pedrope.fallbackMillis)
        var ended = false
        launch {
            session.awaitEnd()
            ended = true
        }
        advanceTimeBy(1_000)
        runCurrent()
        assertFalse(ended)
        session.stop()
        runCurrent()
        assertTrue(ended)
    }

    @Test
    fun `cada audio tiene una duracion de reemplazo`() {
        assertEquals(3_000, EggClip.MalaPersona.fallbackMillis)
        assertEquals(20_000, EggClip.Uiiai.fallbackMillis)
        assertEquals(11_000, EggClip.NoRey.fallbackMillis)
    }
}
