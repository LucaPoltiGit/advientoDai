package com.adviento.calendario.ui.screens.day.components.puzzle

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.minigames.MemoryGame
import com.adviento.calendario.domain.minigames.PuzzleSpec
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.GamePalette
import com.adviento.calendario.ui.theme.Spacing
import kotlinx.coroutines.delay

@Composable
fun MemoryBoard(
    spec: PuzzleSpec.Memory,
    reducedMotion: Boolean,
    onSolved: () -> Unit,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier = Modifier,
) {
    var game by remember { mutableStateOf(MemoryGame.shuffled(spec.pairs)) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(game.isMismatch) {
        if (game.isMismatch) {
            delay(MISMATCH_MILLIS)
            game = game.hideMismatch()
        }
    }

    fun onFlip(index: Int) {
        val before = game
        val after = before.flip(index)
        if (after == before) return
        game = after
        when {
            after.matched.size > before.matched.size -> {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                onSound(SoundEffect.Match)
            }
            after.isMismatch -> haptics.performHapticFeedback(HapticFeedbackType.Reject)
            else -> haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
        if (after.isSolved) onSolved()
    }

    val rows = game.cards.chunked(spec.columns)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        rows.forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                row.forEachIndexed { c, kind ->
                    val index = r * spec.columns + c
                    val icon = GameIcon.memory[kind]
                    MemoryCard(
                        icon = icon,
                        visible = game.isVisible(index),
                        matched = index in game.matched,
                        reducedMotion = reducedMotion,
                        description = if (game.isVisible(index)) {
                            stringResource(R.string.hint_memory_card_shown, index + 1, stringResource(icon.label))
                        } else {
                            stringResource(R.string.hint_memory_card_hidden, index + 1)
                        },
                        onClick = { onFlip(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MemoryCard(
    icon: GameIcon,
    visible: Boolean,
    matched: Boolean,
    reducedMotion: Boolean,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val turn by animateFloatAsState(
        targetValue = if (visible) HALF_TURN else 0f,
        animationSpec = tween(if (reducedMotion) 0 else FLIP_MILLIS),
        label = "flip",
    )
    val shape = MaterialTheme.shapes.small
    val showFace = turn > HALF_TURN / 2
    val borderColor = if (matched) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier
            .aspectRatio(CARD_RATIO)
            .graphicsLayer {
                rotationY = turn
                cameraDistance = CAMERA_DISTANCE * density
            }
            .clip(shape)
            .background(if (showFace) GamePalette.cardFace else GamePalette.cardBack)
            .border(if (matched) 2.dp else 1.dp, borderColor, shape)
            .clickable(enabled = !visible, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (showFace) {
            // La cara se dibuja espejada para que no quede al revés después del giro.
            GameIconImage(icon, Modifier.fillMaxSize().padding(Spacing.sm).graphicsLayer { rotationY = HALF_TURN })
        } else {
            CardBackPattern(Modifier.fillMaxSize())
        }
    }
}

/** Dorso de papel de regalo: rombos claros sobre arándano. */
@Composable
private fun CardBackPattern(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val step = size.minDimension / 3
        var y = step / 2
        var odd = false
        while (y < size.height) {
            var x = if (odd) step else step / 2
            while (x < size.width) {
                drawCircle(GamePalette.cardBackPattern, step * 0.16f, Offset(x, y))
                x += step
            }
            y += step / 2
            odd = !odd
        }
    }
}

private const val HALF_TURN = 180f
private const val FLIP_MILLIS = 260
private const val MISMATCH_MILLIS = 700L
private const val CARD_RATIO = 0.8f
private const val CAMERA_DISTANCE = 12f

@Preview(showBackground = true, widthDp = 320)
@Composable
private fun MemoryBoardPreview() {
    AdvientoTheme { MemoryBoard(PuzzleSpec.Memory(8, 4), reducedMotion = true, onSolved = {}, onSound = {}) }
}
