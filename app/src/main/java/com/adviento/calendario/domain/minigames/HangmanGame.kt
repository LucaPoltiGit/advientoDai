package com.adviento.calendario.domain.minigames

import com.adviento.calendario.model.HANGMAN_ALPHABET

/** Ahorcado: los espacios se ven desde el principio y al perder se vuelve a empezar sin castigo. */
data class HangmanGame(val answer: String, val guessed: Set<Char> = emptySet()) {

    private val letters: Set<Char> = answer.filter { it != ' ' }.toSet()

    val mistakes: Int get() = guessed.count { it !in letters }
    val isWon: Boolean get() = guessed.containsAll(letters)
    val isLost: Boolean get() = !isWon && mistakes >= MAX_MISTAKES
    val isOver: Boolean get() = isWon || isLost

    fun guess(letter: Char): HangmanGame =
        if (isOver || letter !in HANGMAN_ALPHABET || letter in guessed) this else copy(guessed = guessed + letter)

    fun isHit(letter: Char): Boolean = letter in guessed && letter in letters

    /** Cada lugar de la respuesta: la letra si ya salió (o el espacio), `null` si falta. */
    fun revealed(): List<Char?> = answer.map { if (it == ' ' || it in guessed) it else null }

    fun restart(): HangmanGame = HangmanGame(answer)

    companion object {
        const val MAX_MISTAKES = 6
    }
}
