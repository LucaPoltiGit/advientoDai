package com.adviento.calendario.domain.minigames

import kotlin.math.abs
import kotlin.math.sign

data class Cell(val row: Int, val column: Int) {
    fun isNextTo(other: Cell): Boolean = abs(row - other.row) + abs(column - other.column) == 1
}

/** Tablero cuadrado; el color de cada par es su posición en [pairs]. */
data class ConnectBoard(val size: Int, val pairs: List<Pair<Cell, Cell>>) {
    init {
        val ends = pairs.flatMap { listOf(it.first, it.second) }
        require(ends.toSet().size == ends.size) { "Dos extremos comparten celda" }
        require(ends.all { it.row in 0 until size && it.column in 0 until size }) { "Un extremo está fuera del tablero" }
    }

    fun colorOfEnd(cell: Cell): Int? = pairs.indexOfFirst { cell == it.first || cell == it.second }.takeIf { it >= 0 }
}

/**
 * Conectar pares: se arrastra desde un extremo hasta su pareja por celdas vecinas, sin pisar
 * otros caminos. Volver a tocar un extremo borra su camino; tocar un camino lo corta ahí.
 */
data class ConnectGame(
    val board: ConnectBoard,
    val paths: Map<Int, List<Cell>> = emptyMap(),
    val drawing: Int? = null,
) {
    val isSolved: Boolean get() = board.pairs.indices.all(::isConnected)

    fun isConnected(color: Int): Boolean {
        val path = paths[color] ?: return false
        val (a, b) = board.pairs[color]
        return path.size >= 2 && setOf(path.first(), path.last()) == setOf(a, b)
    }

    fun colorAt(cell: Cell): Int? =
        board.colorOfEnd(cell) ?: paths.entries.firstOrNull { cell in it.value }?.key

    fun start(cell: Cell): ConnectGame {
        if (isSolved) return this
        board.colorOfEnd(cell)?.let { color -> return copy(paths = paths + (color to listOf(cell)), drawing = color) }
        val owner = paths.entries.firstOrNull { cell in it.value } ?: return copy(drawing = null)
        val cut = owner.value.take(owner.value.indexOf(cell) + 1)
        return copy(paths = paths + (owner.key to cut), drawing = owner.key)
    }

    fun extend(cell: Cell): ConnectGame {
        val color = drawing ?: return this
        val path = paths[color] ?: return this
        val back = path.indexOf(cell)
        return when {
            back >= 0 -> copy(paths = paths + (color to path.take(back + 1)))
            isConnected(color) || !path.last().isNextTo(cell) -> this
            board.colorOfEnd(cell)?.let { it != color } == true -> this
            paths.any { (other, cells) -> other != color && cell in cells } -> this
            else -> copy(paths = paths + (color to path + cell))
        }
    }

    /** Como [extend], pero avanza de a una celda hacia [cell] si el dedo saltó varias. */
    fun dragTo(cell: Cell): ConnectGame {
        var game = this
        repeat(board.size * 2) {
            val path = game.drawing?.let { game.paths[it] } ?: return game
            val last = path.last()
            if (last == cell) return game
            if (cell in path || last.isNextTo(cell)) return game.extend(cell)
            val dr = cell.row - last.row
            val dc = cell.column - last.column
            val next = if (abs(dr) >= abs(dc)) Cell(last.row + dr.sign, last.column) else Cell(last.row, last.column + dc.sign)
            val moved = game.extend(next)
            if (moved == game) return game
            game = moved
        }
        return game
    }

    fun finish(): ConnectGame = copy(drawing = null)

    fun restart(): ConnectGame = ConnectGame(board)
}
