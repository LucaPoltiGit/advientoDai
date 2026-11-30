package com.adviento.calendario.domain.minigames

import com.adviento.calendario.model.PuzzleGame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleLevelsTest {

    @Test
    fun `los niveles cumplen la especificacion`() {
        assertEquals(PuzzleSpec.Swap(3, 3, showGuide = false), PuzzleLevels.spec(PuzzleGame.Swap, 1))
        assertEquals(PuzzleSpec.Swap(4, 4, showGuide = true), PuzzleLevels.spec(PuzzleGame.Swap, 2))
        assertEquals(6, (PuzzleLevels.spec(PuzzleGame.Memory, 1) as PuzzleSpec.Memory).pairs)
        assertEquals(8, (PuzzleLevels.spec(PuzzleGame.Memory, 2) as PuzzleSpec.Memory).pairs)
        assertEquals(4, (PuzzleLevels.spec(PuzzleGame.Simon, 1) as PuzzleSpec.Simon).steps)
        assertEquals(6, (PuzzleLevels.spec(PuzzleGame.Simon, 2) as PuzzleSpec.Simon).steps)
        val easy = (PuzzleLevels.spec(PuzzleGame.Connect, 1) as PuzzleSpec.Connect).board
        val hard = (PuzzleLevels.spec(PuzzleGame.Connect, 2) as PuzzleSpec.Connect).board
        assertEquals(4 to 3, easy.size to easy.pairs.size)
        assertEquals(5 to 4, hard.size to hard.pairs.size)
    }

    @Test
    fun `los tableros de conectar pares tienen solucion`() {
        listOf(PuzzleLevels.CONNECT_EASY, PuzzleLevels.CONNECT_HARD).forEach { board ->
            val solution = solve(board)
            assertTrue("Sin solución: $board", solution != null)
            // La solución encontrada también se puede jugar con las reglas del juego.
            val played = solution.orEmpty().entries.fold(ConnectGame(board)) { game, (_, path) ->
                path.drop(1).fold(game.start(path.first())) { g, cell -> g.extend(cell) }.finish()
            }
            assertTrue(played.isSolved)
        }
    }

    /** Búsqueda en profundidad: une los pares de a uno sin pisar caminos ni extremos ajenos. */
    private fun solve(board: ConnectBoard): Map<Int, List<Cell>>? {
        fun neighbors(c: Cell) = listOf(Cell(c.row + 1, c.column), Cell(c.row - 1, c.column), Cell(c.row, c.column + 1), Cell(c.row, c.column - 1))
            .filter { it.row in 0 until board.size && it.column in 0 until board.size }

        fun connect(color: Int, used: Set<Cell>, paths: Map<Int, List<Cell>>): Map<Int, List<Cell>>? {
            if (color == board.pairs.size) return paths
            val (from, to) = board.pairs[color]
            fun walk(path: List<Cell>, taken: Set<Cell>): Map<Int, List<Cell>>? {
                val last = path.last()
                if (last == to) return connect(color + 1, taken, paths + (color to path))
                for (next in neighbors(last)) {
                    val foreignEnd = board.colorOfEnd(next)?.let { it != color } == true
                    if (next in taken || foreignEnd) continue
                    walk(path + next, taken + next)?.let { return it }
                }
                return null
            }
            return walk(listOf(from), used + from)
        }
        return connect(0, emptySet(), emptyMap())
    }
}
