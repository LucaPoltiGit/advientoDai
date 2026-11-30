package com.adviento.calendario.ui.screens.day.components.puzzle

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.minigames.PuzzleSpec
import com.adviento.calendario.domain.minigames.SimonGame
import com.adviento.calendario.domain.minigames.SimonGame.Phase
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.GamePalette
import com.adviento.calendario.ui.theme.Spacing
import kotlinx.coroutines.delay

@Composable
fun SimonBoard(
    spec: PuzzleSpec.Simon,
    onSolved: () -> Unit,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier = Modifier,
) {
    var game by remember { mutableStateOf(SimonGame.create(spec.steps, spec.startLength)) }
    var lit by remember { mutableStateOf<Int?>(null) }
    val haptics = LocalHapticFeedback.current

    // Muestra la secuencia de la ronda, o espera un momento y repite la ronda después de un error.
    LaunchedEffect(game.phase, game.roundLength) {
        when (game.phase) {
            Phase.Showing -> {
                delay(PAUSE_BEFORE_MILLIS)
                game.shownSteps.forEach { step ->
                    lit = step
                    onSound(SoundEffect.simonTones[step])
                    delay(spec.stepMillis)
                    lit = null
                    delay(spec.stepMillis / 3)
                }
                game = game.onShowFinished()
            }
            Phase.Failed -> {
                delay(FAILED_PAUSE_MILLIS)
                game = game.retryRound()
            }
            Phase.Input, Phase.Won -> Unit
        }
    }
    // El botón que se toca se ilumina un ratito.
    LaunchedEffect(lit, game.phase) {
        if (lit != null && game.phase == Phase.Input) {
            delay(PRESS_FLASH_MILLIS)
            lit = null
        }
    }

    fun onPress(button: Int) {
        val after = game.press(button)
        if (after == game) return
        game = after
        when (after.phase) {
            Phase.Failed -> {
                haptics.performHapticFeedback(HapticFeedbackType.Reject)
                onSound(SoundEffect.Miss)
            }
            Phase.Won -> {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                onSolved()
            }
            else -> {
                lit = button
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onSound(SoundEffect.simonTones[button])
            }
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            stringResource(
                when (game.phase) {
                    Phase.Showing -> R.string.hint_simon_watch
                    Phase.Input, Phase.Won -> R.string.hint_simon_turn
                    Phase.Failed -> R.string.hint_simon_failed
                },
            ),
            style = MaterialTheme.typography.titleMedium,
            color = if (game.phase == Phase.Failed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        LinearProgressIndicator(
            progress = { game.completedSteps.toFloat() / spec.steps },
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.tertiary,
        )
        Text(
            stringResource(R.string.hint_simon_progress, game.completedSteps, spec.steps),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        (0 until SimonGame.BUTTONS).chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                pair.forEach { button ->
                    SimonButton(
                        index = button,
                        lit = lit == button,
                        enabled = game.phase == Phase.Input,
                        onClick = { onPress(button) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SimonButton(index: Int, lit: Boolean, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val icon = GameIcon.simon[index]
    val color by animateColorAsState(
        if (lit) GamePalette.simonLit[index] else GamePalette.simon[index],
        animationSpec = tween(LIGHT_MILLIS),
        label = "simon",
    )
    val label = stringResource(icon.label)
    Box(
        modifier
            .aspectRatio(BUTTON_RATIO)
            .scale(if (lit) LIT_SCALE else 1f)
            .clip(MaterialTheme.shapes.medium)
            .background(color)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        GameIconImage(icon, Modifier.fillMaxSize().padding(22.dp), tint = GamePalette.snow.copy(alpha = if (lit) 1f else 0.85f))
    }
}

private const val PAUSE_BEFORE_MILLIS = 600L
private const val FAILED_PAUSE_MILLIS = 1_000L
private const val PRESS_FLASH_MILLIS = 220L
private const val LIGHT_MILLIS = 90
private const val BUTTON_RATIO = 1.4f
private const val LIT_SCALE = 1.04f

@Preview(showBackground = true, widthDp = 320)
@Composable
private fun SimonBoardPreview() {
    AdvientoTheme { SimonBoard(PuzzleSpec.Simon(2, 4, 650), onSolved = {}, onSound = {}) }
}
