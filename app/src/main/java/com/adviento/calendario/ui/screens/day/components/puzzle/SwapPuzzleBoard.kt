package com.adviento.calendario.ui.screens.day.components.puzzle

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.minigames.PuzzleSpec
import com.adviento.calendario.domain.minigames.SwapPuzzle
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing
import kotlinx.coroutines.delay

@Composable
fun SwapPuzzleBoard(
    spec: PuzzleSpec.Swap,
    onSolved: () -> Unit,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier = Modifier,
) {
    var puzzle by remember { mutableStateOf(SwapPuzzle.shuffled(spec.columns, spec.rows)) }
    var showGuide by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(showGuide) {
        if (showGuide) {
            delay(GUIDE_MILLIS)
            showGuide = false
        }
    }

    fun onTap(position: Int) {
        val before = puzzle
        val after = before.tap(position)
        puzzle = after
        if (after.tiles == before.tiles) {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            return
        }
        val placed = after.tiles.indices.count(after::isInPlace) > before.tiles.indices.count(before::isInPlace)
        if (placed) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            onSound(SoundEffect.Match)
        }
        if (after.isSolved) onSolved()
    }

    val sceneDescription = stringResource(R.string.hint_swap_scene)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Box(
            Modifier
                .semantics { contentDescription = sceneDescription }
                .fillMaxWidth()
                .aspectRatio(spec.columns.toFloat() / spec.rows)
                .clip(RoundedCornerShape(Spacing.sm)),
        ) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(TILE_GAP)) {
                repeat(spec.rows) { row ->
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(TILE_GAP)) {
                        repeat(spec.columns) { column ->
                            val position = row * spec.columns + column
                            SceneTile(
                                tile = puzzle.tiles[position],
                                columns = spec.columns,
                                rows = spec.rows,
                                selected = puzzle.selected == position,
                                description = stringResource(
                                    if (puzzle.isInPlace(position)) R.string.hint_swap_tile_ok else R.string.hint_swap_tile,
                                    position + 1,
                                ),
                                onClick = { onTap(position) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            androidx.compose.animation.AnimatedVisibility(showGuide, enter = fadeIn(), exit = fadeOut()) {
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .alpha(GUIDE_ALPHA),
                ) { drawWinterScene() }
            }
        }
        if (spec.showGuide) {
            OutlinedButton(onClick = { showGuide = true }, enabled = !showGuide, shape = ButtonShape) {
                Text(stringResource(R.string.hint_swap_guide))
            }
        }
    }
}

@Composable
private fun SceneTile(
    tile: Int,
    columns: Int,
    rows: Int,
    selected: Boolean,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outline = MaterialTheme.colorScheme.tertiary
    Canvas(
        modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = description
                this.selected = selected
            },
    ) {
        drawSceneSlice(tile % columns, tile / columns, columns, rows)
        if (selected) {
            drawRect(outline.copy(alpha = SELECTED_VEIL))
            drawRect(outline, style = Stroke(SELECTED_BORDER.toPx()))
        }
    }
}

/** Dibuja la escena completa corrida para que en esta pieza se vea solo su pedacito. */
private fun DrawScope.drawSceneSlice(column: Int, row: Int, columns: Int, rows: Int) {
    val full = Size(size.width * columns, size.height * rows)
    val dx = -column * size.width
    val dy = -row * size.height
    val tileSize = size
    drawContext.canvas.save()
    drawContext.canvas.clipRect(0f, 0f, tileSize.width, tileSize.height)
    drawContext.transform.translate(dx, dy)
    drawContext.size = full
    drawWinterScene()
    drawContext.size = tileSize
    drawContext.transform.translate(-dx, -dy)
    drawContext.canvas.restore()
}

private val TILE_GAP = 2.dp
private val SELECTED_BORDER = 3.dp
private const val GUIDE_MILLIS = 2_000L
private const val GUIDE_ALPHA = 0.55f
private const val SELECTED_VEIL = 0.25f

@Preview(showBackground = true, widthDp = 320)
@Composable
private fun SwapPuzzleBoardPreview() {
    AdvientoTheme { SwapPuzzleBoard(PuzzleSpec.Swap(4, 4, showGuide = true), onSolved = {}, onSound = {}) }
}
