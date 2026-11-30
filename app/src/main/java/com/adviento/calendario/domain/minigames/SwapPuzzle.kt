package com.adviento.calendario.domain.minigames

import kotlin.random.Random

/**
 * Rompecabezas de intercambio: `tiles[posición]` es la pieza que hay en esa posición.
 * Se toca una pieza, después otra, y cambian de lugar.
 */
data class SwapPuzzle(
    val columns: Int,
    val rows: Int,
    val tiles: List<Int>,
    val selected: Int? = null,
) {
    init {
        require(tiles.sorted() == List(columns * rows) { it }) { "Las piezas no forman la grilla" }
    }

    val isSolved: Boolean get() = tiles.withIndex().all { (position, tile) -> position == tile }

    fun isInPlace(position: Int): Boolean = tiles[position] == position

    fun tap(position: Int): SwapPuzzle {
        val first = selected
        return when {
            isSolved || position !in tiles.indices -> this
            first == null -> copy(selected = position)
            first == position -> copy(selected = null)
            else -> copy(tiles = tiles.swapped(first, position), selected = null)
        }
    }

    companion object {
        /** Ninguna pieza arranca en su lugar, así no hay nada resuelto de regalo. */
        fun shuffled(columns: Int, rows: Int, random: Random = Random.Default): SwapPuzzle {
            val count = columns * rows
            var tiles: List<Int>
            do {
                tiles = List(count) { it }.shuffled(random)
            } while (tiles.withIndex().any { (position, tile) -> position == tile })
            return SwapPuzzle(columns, rows, tiles)
        }
    }
}

private fun List<Int>.swapped(a: Int, b: Int): List<Int> =
    toMutableList().also {
        it[a] = this[b]
        it[b] = this[a]
    }
