package com.adviento.calendario.ui.screens.day.components.puzzle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import com.adviento.calendario.R
import com.adviento.calendario.domain.minigames.Cell
import com.adviento.calendario.domain.minigames.ConnectGame
import com.adviento.calendario.domain.minigames.PuzzleLevels
import com.adviento.calendario.domain.minigames.PuzzleSpec
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.GamePalette

/**
 * Conectar pares: se arrastra el dedo desde un punto hasta su pareja. También se puede jugar a
 * toques: tocar un punto y después las celdas vecinas, una por una.
 */
@Composable
fun ConnectPairsBoard(
    spec: PuzzleSpec.Connect,
    onSolved: () -> Unit,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier = Modifier,
) {
    var game by remember { mutableStateOf(ConnectGame(spec.board)) }
    val haptics = LocalHapticFeedback.current
    val currentOnSolved by rememberUpdatedState(onSolved)
    val currentOnSound by rememberUpdatedState(onSound)

    fun update(next: ConnectGame) {
        val before = game
        if (next == before) return
        game = next
        val newlyConnected = spec.board.pairs.indices.count(next::isConnected) > spec.board.pairs.indices.count(before::isConnected)
        if (newlyConnected) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            currentOnSound(SoundEffect.Match)
        } else if (next.paths != before.paths) {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
        if (next.isSolved && !before.isSolved) currentOnSolved()
    }

    val board = spec.board
    val grid = MaterialTheme.colorScheme.surfaceContainer
    val gridLine = MaterialTheme.colorScheme.outlineVariant
    val connectedCount = board.pairs.indices.count(game::isConnected)
    val description = stringResource(R.string.hint_connect_board, board.size, connectedCount, board.pairs.size)

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { contentDescription = description }
            .pointerInput(board) {
                // El camino arranca donde se apoyó el dedo (no donde se nota el arrastre). Si se
                // apoya en una celda vecina al final del camino que se está armando, lo continúa:
                // así también se juega a toques.
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val cell = cellAt(down.position, size, board.size) ?: return@awaitEachGesture
                    val path = game.drawing?.let { game.paths[it] }
                    update(if (path != null && path.last().isNextTo(cell)) game.extend(cell) else game.start(cell))
                    down.consume()
                    drag(down.id) { change ->
                        cellAt(change.position, size, board.size)?.let { update(game.dragTo(it)) }
                        change.consume()
                    }
                }
            },
    ) {
        val cellSize = size.width / board.size
        val gap = cellSize * 0.06f
        for (row in 0 until board.size) {
            for (column in 0 until board.size) {
                drawRoundRect(
                    grid,
                    topLeft = Offset(column * cellSize + gap, row * cellSize + gap),
                    size = Size(cellSize - gap * 2, cellSize - gap * 2),
                    cornerRadius = CornerRadius(cellSize * 0.12f),
                )
            }
        }
        fun centerOf(cell: Cell) = Offset((cell.column + 0.5f) * cellSize, (cell.row + 0.5f) * cellSize)

        game.paths.forEach { (color, cells) ->
            val tint = GamePalette.connect[color]
            cells.forEach { cell ->
                drawRoundRect(
                    tint.copy(alpha = 0.18f),
                    topLeft = Offset(cell.column * cellSize + gap, cell.row * cellSize + gap),
                    size = Size(cellSize - gap * 2, cellSize - gap * 2),
                    cornerRadius = CornerRadius(cellSize * 0.12f),
                )
            }
            if (cells.size >= 2) {
                val path = Path().apply {
                    moveTo(centerOf(cells.first()).x, centerOf(cells.first()).y)
                    cells.drop(1).forEach { lineTo(centerOf(it).x, centerOf(it).y) }
                }
                drawPath(path, tint, style = Stroke(cellSize * 0.28f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        board.pairs.forEachIndexed { color, (a, b) ->
            val tint = GamePalette.connect[color]
            listOf(a, b).forEach { end ->
                drawCircle(tint, cellSize * 0.32f, centerOf(end))
                drawCircle(GamePalette.snow, cellSize * 0.32f, centerOf(end), style = Stroke(cellSize * 0.05f))
                if (game.isConnected(color)) drawCircle(GamePalette.snow, cellSize * 0.09f, centerOf(end))
            }
        }
        drawRect(gridLine, style = Stroke(1f))
    }
}

private fun cellAt(offset: Offset, size: IntSize, cells: Int): Cell? {
    val cellSize = size.width.toFloat() / cells
    val column = (offset.x / cellSize).toInt()
    val row = (offset.y / cellSize).toInt()
    return if (offset.x >= 0 && offset.y >= 0 && row in 0 until cells && column in 0 until cells) Cell(row, column) else null
}

@Preview(showBackground = true, widthDp = 320)
@Composable
private fun ConnectPairsBoardPreview() {
    AdvientoTheme {
        ConnectPairsBoard(
            PuzzleSpec.Connect(PuzzleLevels.CONNECT_HARD),
            onSolved = {},
            onSound = {},
        )
    }
}
