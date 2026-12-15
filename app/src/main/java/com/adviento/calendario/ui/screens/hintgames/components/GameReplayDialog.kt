package com.adviento.calendario.ui.screens.hintgames.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.adviento.calendario.R
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.games.hangman.HangmanContent
import com.adviento.calendario.ui.components.games.puzzle.PuzzleHost
import com.adviento.calendario.ui.components.games.puzzle.bodyRes
import com.adviento.calendario.ui.screens.hintgames.ReplayGame
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing

/**
 * Pantalla para volver a jugar el ahorcado o el puzzle de un día. No guarda nada y, al ganar, no
 * muestra el escondite: solo festeja y ofrece jugar otra vez.
 */
@Composable
fun GameReplayDialog(
    game: ReplayGame,
    reducedMotion: Boolean,
    onSound: (SoundEffect) -> Unit,
    onDismiss: () -> Unit,
) {
    var round by rememberSaveable { mutableIntStateOf(0) }
    var won by rememberSaveable { mutableStateOf(false) }
    val onSolved = {
        won = true
        onSound(SoundEffect.HintSolved)
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(
                Modifier
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(game.hint.gameTitleRes()),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.semantics { heading() },
                        )
                        Text(
                            stringResource(R.string.hint_games_day, game.day),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.hint_games_close))
                    }
                }
                if (won) {
                    WonBanner(onPlayAgain = {
                        won = false
                        round++
                    })
                }
                key(round) {
                    when (val hint = game.hint) {
                        is DayHint.Hangman -> {
                            Text(stringResource(R.string.hint_hangman_body), style = MaterialTheme.typography.bodyMedium)
                            HangmanContent(hint, reducedMotion, onSolved, onSound)
                        }
                        is DayHint.Puzzle -> {
                            Text(stringResource(hint.game.bodyRes()), style = MaterialTheme.typography.bodyMedium)
                            PuzzleHost(hint.game, hint.level, reducedMotion, onSolved, onSound)
                        }
                        is DayHint.Riddle -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun WonBanner(onPlayAgain: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            Modifier.padding(start = Spacing.md, end = Spacing.sm, top = Spacing.sm, bottom = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.hint_games_won),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f),
            )
            Button(onClick = onPlayAgain, shape = ButtonShape, modifier = Modifier.heightIn(min = Spacing.touchTarget)) {
                Text(stringResource(R.string.hint_games_again))
            }
        }
    }
}
