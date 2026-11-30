package com.adviento.calendario.domain.minigames

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HangmanGameTest {

    @Test
    fun `los espacios se ven desde el principio`() {
        assertEquals(listOf(null, null, ' ', null, null, null, null), HangmanGame("TU ROPA").revealed())
    }

    @Test
    fun `adivinar todas las letras gana`() {
        val game = "LIBROS".fold(HangmanGame("LIBROS")) { g, c -> g.guess(c) }
        assertTrue(game.isWon)
        assertEquals(0, game.mistakes)
        assertEquals("LIBROS".toList(), game.revealed())
    }

    @Test
    fun `seis errores pierde, no muestra la palabra y reiniciar empieza de cero`() {
        val lost = "ZXWKQV".fold(HangmanGame("ESPEJO")) { g, c -> g.guess(c) }
        assertTrue(lost.isLost)
        assertTrue(lost.revealed().all { it == null })
        assertEquals(lost, lost.guess('E'))
        val again = lost.restart()
        assertEquals(0, again.mistakes)
        assertFalse(again.isOver)
    }

    @Test
    fun `repetir una letra o tocar algo raro no cuenta`() {
        val game = HangmanGame("MOUSEPAD").guess('Z')
        assertEquals(game, game.guess('Z'))
        assertEquals(game, game.guess('1'))
        assertEquals(1, game.mistakes)
    }

    @Test
    fun `la enie es una letra mas`() {
        val game = HangmanGame("ÑU").guess('Ñ')
        assertTrue(game.isHit('Ñ'))
        assertFalse(game.isHit('N'))
    }
}
