package com.adviento.calendario.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class DayHintTest {

    private fun decode(json: String) = Json.decodeFromString<DayHint>(json)

    @Test
    fun `lee los tres tipos de pista`() {
        assertEquals(
            DayHint.Riddle("Verso", "Extra", "Almohada"),
            decode("""{"type":"riddle","verses":"Verso","extraHint":"Extra","place":"Almohada"}"""),
        )
        assertEquals(
            DayHint.Hangman("TU ROPA", "Ayuda", "Armario"),
            decode("""{"type":"hangman","answer":"TU ROPA","help":"Ayuda","place":"Armario"}"""),
        )
        assertEquals(
            DayHint.Puzzle(PuzzleGame.Connect, 2, "Silla"),
            decode("""{"type":"puzzle","game":"connect","level":2,"place":"Silla"}"""),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `el ahorcado no acepta minusculas ni tildes`() {
        DayHint.Hangman("Cajón", "Ayuda", "Lugar")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `el puzzle solo tiene niveles 1 y 2`() {
        DayHint.Puzzle(PuzzleGame.Swap, 3, "Lugar")
    }
}
