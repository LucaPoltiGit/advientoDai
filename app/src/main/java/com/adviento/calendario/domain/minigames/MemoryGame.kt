package com.adviento.calendario.domain.minigames

import kotlin.random.Random

/**
 * Memotest: `cards[i]` es el dibujo de la carta i. Con dos cartas distintas boca arriba no se
 * puede dar vuelta otra hasta que se llame a [hideMismatch].
 */
data class MemoryGame(
    val cards: List<Int>,
    val faceUp: List<Int> = emptyList(),
    val matched: Set<Int> = emptySet(),
) {
    val isMismatch: Boolean get() = faceUp.size == 2
    val isSolved: Boolean get() = matched.size == cards.size

    fun isVisible(index: Int): Boolean = index in matched || index in faceUp

    fun flip(index: Int): MemoryGame {
        if (isSolved || isMismatch || index !in cards.indices || isVisible(index)) return this
        val up = faceUp + index
        return when {
            up.size < 2 -> copy(faceUp = up)
            cards[up[0]] == cards[up[1]] -> copy(faceUp = emptyList(), matched = matched + up)
            else -> copy(faceUp = up)
        }
    }

    fun hideMismatch(): MemoryGame = if (isMismatch) copy(faceUp = emptyList()) else this

    companion object {
        fun shuffled(pairs: Int, random: Random = Random.Default): MemoryGame =
            MemoryGame(List(pairs * 2) { it / 2 }.shuffled(random))
    }
}
