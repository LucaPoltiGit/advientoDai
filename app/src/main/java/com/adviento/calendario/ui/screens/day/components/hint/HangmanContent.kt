package com.adviento.calendario.ui.screens.day.components.hint

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.BuildConfig
import com.adviento.calendario.R
import com.adviento.calendario.domain.minigames.HangmanGame
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.HANGMAN_ALPHABET
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Fraunces
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun HangmanContent(
    hangman: DayHint.Hangman,
    reducedMotion: Boolean,
    onSolved: () -> Unit,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier = Modifier,
    // La versión final no muestra la ayuda (decisión de la persona a cargo); la de prueba sí.
    showHelp: Boolean = BuildConfig.DEBUG,
) {
    var game by remember(hangman.answer) { mutableStateOf(HangmanGame(hangman.answer)) }
    val haptics = LocalHapticFeedback.current

    fun onLetter(letter: Char) {
        val after = game.guess(letter)
        if (after == game) return
        game = after
        when {
            after.isWon -> {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                onSolved()
            }
            after.isHit(letter) -> {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onSound(SoundEffect.Match)
            }
            else -> {
                haptics.performHapticFeedback(HapticFeedbackType.Reject)
                onSound(SoundEffect.Miss)
            }
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        if (showHelp) {
            Text(stringResource(R.string.hint_hangman_help, hangman.help), style = MaterialTheme.typography.bodyLarge)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            MeltingSnowman(
                mistakes = game.mistakes,
                won = game.isWon,
                description = stringResource(R.string.hint_snowman, game.mistakes, HangmanGame.MAX_MISTAKES),
                reducedMotion = reducedMotion,
                modifier = Modifier.size(width = 140.dp, height = 180.dp),
            )
            Text(
                if (game.isLost) {
                    stringResource(R.string.hint_hangman_lost)
                } else {
                    val lives = HangmanGame.MAX_MISTAKES - game.mistakes
                    pluralStringResource(R.plurals.hint_hangman_lives, lives, lives)
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (game.isLost) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        AnswerSlots(game)
        if (game.isLost) {
            Button(onClick = { game = game.restart() }, shape = ButtonShape) {
                Text(stringResource(R.string.hint_hangman_retry))
            }
        } else {
            LetterKeyboard(game, ::onLetter)
        }
    }
}

/** Una cajita por letra, agrupadas por palabra para que no se corten al pasar de renglón. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnswerSlots(game: HangmanGame) {
    val revealed = game.revealed()
    val blank = stringResource(R.string.hint_hangman_blank)
    val spoken = revealed.joinToString(" ") { it?.toString() ?: blank }
    val words = buildList {
        var current = mutableListOf<Char?>()
        revealed.forEach { c ->
            if (c == ' ') {
                add(current)
                current = mutableListOf()
            } else {
                current += c
            }
        }
        add(current)
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = spoken },
    ) {
        words.forEach { word ->
            Row(horizontalArrangement = Arrangement.spacedBy(SLOT_GAP)) {
                word.forEach { letter -> LetterSlot(letter) }
            }
        }
    }
}

@Composable
private fun LetterSlot(letter: Char?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            letter?.toString() ?: "",
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = Fraunces),
            textAlign = TextAlign.Center,
            modifier = Modifier.width(SLOT_WIDTH),
        )
        Box(
            Modifier
                .width(SLOT_WIDTH)
                .height(2.dp)
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}

/** Teclado de 27 letras en filas de 7; las usadas quedan marcadas como acierto o error. */
@Composable
private fun LetterKeyboard(game: HangmanGame, onLetter: (Char) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(KEY_GAP)) {
        HANGMAN_ALPHABET.chunked(KEYS_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(KEY_GAP)) {
                row.forEach { letter -> LetterKey(letter, game, onLetter, Modifier.weight(1f)) }
                repeat(KEYS_PER_ROW - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun LetterKey(letter: Char, game: HangmanGame, onLetter: (Char) -> Unit, modifier: Modifier = Modifier) {
    val used = letter in game.guessed
    val hit = game.isHit(letter)
    val colors = MaterialTheme.colorScheme
    val description = stringResource(
        when {
            hit -> R.string.hint_hangman_letter_hit
            used -> R.string.hint_hangman_letter_miss
            else -> R.string.hint_hangman_letter
        },
        letter.toString(),
    )
    Surface(
        onClick = { onLetter(letter) },
        enabled = !used,
        shape = MaterialTheme.shapes.small,
        color = when {
            hit -> colors.primaryContainer
            used -> colors.surfaceContainer
            else -> colors.surfaceContainerLowest
        },
        contentColor = when {
            hit -> colors.onPrimaryContainer
            used -> colors.onSurfaceVariant.copy(alpha = USED_ALPHA)
            else -> colors.onSurface
        },
        border = if (used) null else BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier
            .height(Spacing.touchTarget)
            .semantics { contentDescription = description },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(letter.toString(), style = MaterialTheme.typography.titleMedium)
        }
    }
}

private const val KEYS_PER_ROW = 7
private const val USED_ALPHA = 0.5f
private val KEY_GAP = 4.dp
private val SLOT_WIDTH = 22.dp
private val SLOT_GAP = 4.dp

@Preview(showBackground = true, widthDp = 340)
@Composable
private fun HangmanContentPreview() {
    AdvientoTheme {
        HangmanContent(
            DayHint.Hangman("PRENSA DE ENCUADERNAR", "Donde prensás tus cuadernos.", "Prensa"),
            reducedMotion = true,
            onSolved = {},
            onSound = {},
        )
    }
}
