package com.adviento.calendario.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Cómo se llega al escondite del día. En `calendario.json` se elige con `"type"`:
 * `riddle`, `hangman` o `puzzle`.
 */
@Serializable
sealed interface DayHint {
    /** Dónde está escondido; en la adivinanza solo lo ve el Tester. */
    val place: String

    @Serializable
    @SerialName("riddle")
    data class Riddle(val verses: String, val extraHint: String, override val place: String) : DayHint {
        init {
            require(verses.isNotBlank()) { "La adivinanza está vacía" }
        }
    }

    @Serializable
    @SerialName("hangman")
    data class Hangman(val answer: String, val help: String, override val place: String) : DayHint {
        init {
            require(answer.any { it != ' ' } && answer.all { it == ' ' || it in HANGMAN_ALPHABET }) {
                "La palabra del ahorcado \"$answer\" solo puede tener letras mayúsculas sin tilde y espacios"
            }
        }
    }

    @Serializable
    @SerialName("puzzle")
    data class Puzzle(val game: PuzzleGame, val level: Int, override val place: String) : DayHint {
        init {
            require(level in PUZZLE_LEVELS) { "El nivel del puzzle tiene que ser 1 o 2" }
        }
    }
}

@Serializable
enum class PuzzleGame {
    @SerialName("swap") Swap,
    @SerialName("memory") Memory,
    @SerialName("simon") Simon,
    @SerialName("connect") Connect,
}

/** Las 27 letras del teclado del ahorcado, con la Ñ en su lugar. */
val HANGMAN_ALPHABET: List<Char> = ('A'..'N') + 'Ñ' + ('O'..'Z')

private val PUZZLE_LEVELS = 1..2
