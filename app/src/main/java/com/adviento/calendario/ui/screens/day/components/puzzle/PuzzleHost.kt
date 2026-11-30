package com.adviento.calendario.ui.screens.day.components.puzzle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.annotation.StringRes
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.domain.minigames.PuzzleLevels
import com.adviento.calendario.domain.minigames.PuzzleSpec
import com.adviento.calendario.model.PuzzleGame
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

/** Elige el minijuego del día y le agrega el botón de reiniciar tablero. */
@Composable
fun PuzzleHost(
    game: PuzzleGame,
    level: Int,
    reducedMotion: Boolean,
    onPuzzleSolved: () -> Unit,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier = Modifier,
) {
    var round by rememberSaveable { mutableIntStateOf(0) }
    val spec = PuzzleLevels.spec(game, level)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        key(round) {
            when (spec) {
                is PuzzleSpec.Swap -> SwapPuzzleBoard(spec, onPuzzleSolved, onSound)
                is PuzzleSpec.Memory -> MemoryBoard(spec, reducedMotion, onPuzzleSolved, onSound)
                is PuzzleSpec.Simon -> SimonBoard(spec, onPuzzleSolved, onSound)
                is PuzzleSpec.Connect -> ConnectPairsBoard(spec, onPuzzleSolved, onSound)
            }
        }
        TextButton(onClick = { round++ }, modifier = Modifier.heightIn(min = Spacing.touchTarget)) {
            Icon(painterResource(R.drawable.ic_refresh), contentDescription = null)
            Text(
                stringResource(R.string.hint_puzzle_restart),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = Spacing.xs),
            )
        }
    }
}

@StringRes
fun PuzzleGame.bodyRes(): Int = when (this) {
    PuzzleGame.Swap -> R.string.hint_swap_body
    PuzzleGame.Memory -> R.string.hint_memory_body
    PuzzleGame.Simon -> R.string.hint_simon_body
    PuzzleGame.Connect -> R.string.hint_connect_body
}

@Preview(showBackground = true, widthDp = 320)
@Composable
private fun PuzzleHostPreview() {
    AdvientoTheme { PuzzleHost(PuzzleGame.Memory, 1, reducedMotion = true, onPuzzleSolved = {}, onSound = {}) }
}
