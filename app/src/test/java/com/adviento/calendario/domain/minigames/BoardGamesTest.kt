package com.adviento.calendario.domain.minigames

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardGamesTest {

    @Test
    fun `el rompecabezas arranca sin piezas en su lugar`() {
        repeat(30) { seed ->
            val puzzle = SwapPuzzle.shuffled(4, 4, Random(seed))
            assertTrue(puzzle.tiles.indices.none(puzzle::isInPlace))
            assertFalse(puzzle.isSolved)
        }
    }

    @Test
    fun `tocar dos piezas las intercambia y tocar la misma la suelta`() {
        val puzzle = SwapPuzzle(2, 1, listOf(1, 0))
        assertEquals(0, puzzle.tap(0).selected)
        assertNull(puzzle.tap(0).tap(0).selected)
        val solved = puzzle.tap(0).tap(1)
        assertEquals(listOf(0, 1), solved.tiles)
        assertTrue(solved.isSolved)
        assertEquals(solved, solved.tap(0))
    }

    @Test
    fun `memotest - un par igual queda y uno distinto espera para darse vuelta`() {
        val game = MemoryGame(listOf(0, 1, 0, 1))
        val matched = game.flip(0).flip(2)
        assertEquals(setOf(0, 2), matched.matched)
        assertTrue(matched.faceUp.isEmpty())

        val mismatch = matched.flip(1).flip(0)
        assertEquals(matched.flip(1), mismatch)

        val wrong = game.flip(0).flip(1)
        assertTrue(wrong.isMismatch)
        assertEquals(wrong, wrong.flip(3))
        assertTrue(wrong.hideMismatch().faceUp.isEmpty())
    }

    @Test
    fun `memotest - completar todos los pares gana`() {
        val game = MemoryGame(listOf(0, 0, 1, 1)).flip(0).flip(1).flip(2).flip(3)
        assertTrue(game.isSolved)
    }

    @Test
    fun `memotest - mezcla la cantidad justa de pares`() {
        val game = MemoryGame.shuffled(8, Random(3))
        assertEquals(16, game.cards.size)
        assertTrue(game.cards.groupingBy { it }.eachCount().values.all { it == 2 })
    }

    @Test
    fun `simon - cada ronda suma un paso hasta ganar`() {
        var game = SimonGame(listOf(0, 1, 2, 3), roundLength = 2)
        for (round in 2..4) {
            assertEquals(SimonGame.Phase.Showing, game.phase)
            game = game.onShowFinished()
            game.shownSteps.forEach { game = game.press(it) }
        }
        assertEquals(SimonGame.Phase.Won, game.phase)
        assertEquals(4, game.completedSteps)
    }

    @Test
    fun `simon - un error repite la misma ronda`() {
        val game = SimonGame(listOf(0, 1, 2), roundLength = 2).onShowFinished().press(0).press(3)
        assertEquals(SimonGame.Phase.Failed, game.phase)
        val retry = game.retryRound()
        assertEquals(SimonGame.Phase.Showing, retry.phase)
        assertEquals(2, retry.roundLength)
        assertEquals(0, retry.inputCount)
    }

    @Test
    fun `simon - mientras muestra no acepta toques y nunca repite boton seguido`() {
        val game = SimonGame.create(steps = 6, startLength = 3, random = Random(1))
        assertEquals(game, game.press(game.sequence.first()))
        assertEquals(3, game.roundLength)
        assertTrue(game.sequence.zipWithNext().none { (a, b) -> a == b })
    }

    @Test
    fun `conectar - arrastrar une el par y no pisa otros caminos`() {
        val board = ConnectBoard(3, listOf(Cell(0, 0) to Cell(0, 2), Cell(1, 0) to Cell(1, 2)))
        var game = ConnectGame(board).start(Cell(0, 0)).dragTo(Cell(0, 2)).finish()
        assertTrue(game.isConnected(0))

        game = game.start(Cell(1, 0)).extend(Cell(0, 0))
        assertEquals(listOf(Cell(1, 0)), game.paths[1])
        game = game.dragTo(Cell(1, 2)).finish()
        assertTrue(game.isSolved)
    }

    @Test
    fun `conectar - volver sobre el camino lo corta y tocar el extremo lo borra`() {
        val board = ConnectBoard(3, listOf(Cell(0, 0) to Cell(2, 2)))
        var game = ConnectGame(board).start(Cell(0, 0)).dragTo(Cell(0, 2))
        assertEquals(3, game.paths.getValue(0).size)
        game = game.extend(Cell(0, 1))
        assertEquals(listOf(Cell(0, 0), Cell(0, 1)), game.paths[0])
        game = game.finish().start(Cell(0, 0))
        assertEquals(listOf(Cell(0, 0)), game.paths[0])
    }

    @Test
    fun `conectar - no se puede pasar por el extremo de otro color`() {
        val board = ConnectBoard(3, listOf(Cell(0, 0) to Cell(0, 2), Cell(0, 1) to Cell(2, 1)))
        val game = ConnectGame(board).start(Cell(0, 0))
        assertEquals(game, game.extend(Cell(0, 1)))
    }
}
