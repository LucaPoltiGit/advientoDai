package com.adviento.calendario.domain.minigames

import com.adviento.calendario.model.PuzzleGame

/** Qué se juega en cada nivel. Los 8 días de puzzle son 4 juegos × 2 niveles. */
sealed interface PuzzleSpec {
    data class Swap(val columns: Int, val rows: Int, val showGuide: Boolean) : PuzzleSpec
    data class Memory(val pairs: Int, val columns: Int) : PuzzleSpec
    data class Simon(val startLength: Int, val steps: Int, val stepMillis: Long) : PuzzleSpec
    data class Connect(val board: ConnectBoard) : PuzzleSpec
}

object PuzzleLevels {

    fun spec(game: PuzzleGame, level: Int): PuzzleSpec {
        val hard = level >= 2
        return when (game) {
            PuzzleGame.Swap -> if (hard) PuzzleSpec.Swap(4, 4, showGuide = true) else PuzzleSpec.Swap(3, 3, showGuide = false)
            PuzzleGame.Memory -> if (hard) PuzzleSpec.Memory(pairs = 8, columns = 4) else PuzzleSpec.Memory(pairs = 6, columns = 3)
            PuzzleGame.Simon -> if (hard) {
                PuzzleSpec.Simon(startLength = 3, steps = 6, stepMillis = 420)
            } else {
                PuzzleSpec.Simon(startLength = 2, steps = 4, stepMillis = 650)
            }
            PuzzleGame.Connect -> PuzzleSpec.Connect(if (hard) CONNECT_HARD else CONNECT_EASY)
        }
    }

    /** 4×4 con 3 pares. Hay solución (ver `PuzzleLevelsTest`). */
    val CONNECT_EASY = ConnectBoard(
        size = 4,
        pairs = listOf(
            Cell(0, 0) to Cell(2, 2),
            Cell(0, 3) to Cell(3, 2),
            Cell(1, 1) to Cell(3, 0),
        ),
    )

    /** 5×5 con 4 pares que se rodean entre sí. Hay solución (ver `PuzzleLevelsTest`). */
    val CONNECT_HARD = ConnectBoard(
        size = 5,
        pairs = listOf(
            Cell(0, 0) to Cell(2, 3),
            Cell(0, 4) to Cell(4, 3),
            Cell(1, 0) to Cell(3, 3),
            Cell(2, 0) to Cell(4, 2),
        ),
    )
}
