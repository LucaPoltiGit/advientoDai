package com.adviento.calendario.domain.minigames

import kotlin.random.Random

/**
 * Simón: muestra los primeros [roundLength] pasos de [sequence] y hay que repetirlos. Cada ronda
 * suma un paso hasta llegar al largo total. Un error repite la misma ronda.
 */
data class SimonGame(
    val sequence: List<Int>,
    val roundLength: Int,
    val inputCount: Int = 0,
    val phase: Phase = Phase.Showing,
) {
    enum class Phase { Showing, Input, Failed, Won }

    val shownSteps: List<Int> get() = sequence.take(roundLength)

    /** Rondas que ya se completaron, para el contador de progreso. */
    val completedSteps: Int get() = if (phase == Phase.Won) sequence.size else roundLength - 1

    fun onShowFinished(): SimonGame = if (phase == Phase.Showing) copy(phase = Phase.Input, inputCount = 0) else this

    fun press(button: Int): SimonGame {
        if (phase != Phase.Input) return this
        if (sequence[inputCount] != button) return copy(phase = Phase.Failed)
        val next = inputCount + 1
        return when {
            next < roundLength -> copy(inputCount = next)
            roundLength == sequence.size -> copy(inputCount = next, phase = Phase.Won)
            else -> copy(roundLength = roundLength + 1, inputCount = 0, phase = Phase.Showing)
        }
    }

    fun retryRound(): SimonGame = if (phase == Phase.Failed) copy(phase = Phase.Showing, inputCount = 0) else this

    companion object {
        const val BUTTONS = 4

        /** Nunca repite el mismo botón dos veces seguidas, para que se vea cada paso. */
        fun create(steps: Int, startLength: Int, random: Random = Random.Default): SimonGame {
            val sequence = mutableListOf<Int>()
            repeat(steps) {
                val options = (0 until BUTTONS).filter { it != sequence.lastOrNull() }
                sequence += options.random(random)
            }
            return SimonGame(sequence, roundLength = startLength.coerceAtMost(steps))
        }
    }
}
