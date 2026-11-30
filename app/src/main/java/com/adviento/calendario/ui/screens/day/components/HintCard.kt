package com.adviento.calendario.ui.screens.day.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.PuzzleGame
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.components.titleRes
import com.adviento.calendario.ui.screens.day.components.hint.HangmanContent
import com.adviento.calendario.ui.screens.day.components.hint.HiddenPlaceReveal
import com.adviento.calendario.ui.screens.day.components.hint.RiddleContent
import com.adviento.calendario.ui.screens.day.components.puzzle.PuzzleHost
import com.adviento.calendario.ui.screens.day.components.puzzle.bodyRes
import com.adviento.calendario.ui.theme.AdvientoTheme

/**
 * La pista del día: una adivinanza, un ahorcado o un puzzle. Al resolver el ahorcado o el puzzle
 * aparece el escondite; en la adivinanza, resolver es pedir la pista extra.
 */
@Composable
fun HintCard(
    hint: DayHint,
    solved: Boolean,
    reducedMotion: Boolean,
    onSolved: () -> Unit,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier) {
        Text(
            stringResource(R.string.label_hint),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
        when (hint) {
            is DayHint.Riddle -> {
                HintTitle(stringResource(R.string.hint_riddle_title))
                RiddleContent(hint, extraShown = solved, onExtraRequested = onSolved)
            }
            is DayHint.Hangman -> {
                HintTitle(stringResource(R.string.hint_hangman_title))
                if (solved) {
                    HiddenPlaceReveal(hint.place, reducedMotion)
                } else {
                    Text(stringResource(R.string.hint_hangman_body), style = MaterialTheme.typography.bodyMedium)
                    HangmanContent(hint, reducedMotion, onSolved, onSound)
                }
            }
            is DayHint.Puzzle -> {
                HintTitle(stringResource(hint.game.titleRes()))
                Text(
                    stringResource(R.string.hint_puzzle_level, hint.level),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (solved) {
                    HiddenPlaceReveal(hint.place, reducedMotion)
                } else {
                    Text(stringResource(hint.game.bodyRes()), style = MaterialTheme.typography.bodyMedium)
                    PuzzleHost(hint.game, hint.level, reducedMotion, onSolved, onSound)
                }
            }
        }
    }
}

@Composable
private fun HintTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.semantics { heading() },
    )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun HintCardPuzzlePreview() {
    AdvientoTheme {
        HintCard(DayHint.Puzzle(PuzzleGame.Simon, 1, "En su mueble de maquillaje"), false, true, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun HintCardSolvedPreview() {
    AdvientoTheme {
        HintCard(DayHint.Hangman("LIBROS", "Páginas, historias y tapas.", "Entre los libros"), true, true, {}, {})
    }
}
