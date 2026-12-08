package com.adviento.calendario.ui.screens.found

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.components.ScreenHeader
import com.adviento.calendario.ui.screens.found.components.EggSimulatorDialog
import com.adviento.calendario.ui.screens.found.components.FoundCard
import com.adviento.calendario.ui.screens.found.components.GameCard
import com.adviento.calendario.ui.screens.found.components.GameReplayDialog
import com.adviento.calendario.ui.components.Garland
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.PuzzleGame
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.SilentClipSession
import com.adviento.calendario.sound.SoundEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun FoundScreen(
    uiState: FoundUiState,
    playClip: ClipPlayer,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier = Modifier,
) {
    var simulated by rememberSaveable { mutableStateOf<EasterEggId?>(null) }
    var playingDay by rememberSaveable { mutableStateOf<Int?>(null) }
    val reducedMotion = rememberReducedMotion()
    when (uiState) {
        FoundUiState.Loading -> Unit
        FoundUiState.StorageError -> MessagePanel(
            stringResource(R.string.storage_error_title),
            stringResource(R.string.storage_error_body),
            modifier,
        )
        is FoundUiState.Ready -> LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ScreenHeader(
                    stringResource(R.string.found_title),
                    pluralStringResource(R.plurals.found_count, uiState.foundCount, uiState.foundCount, uiState.items.size),
                )
            }
            items(uiState.items, key = { it.id }) { item -> FoundCard(item, onOpen = { simulated = item.id }) }
            item(span = { GridItemSpan(maxLineSpan) }) {
                GamesHeader(empty = uiState.games.isEmpty(), modifier = Modifier.padding(top = Spacing.lg))
            }
            items(uiState.games, key = { "juego-${it.day}" }) { game -> GameCard(game, onPlay = { playingDay = game.day }) }
        }
    }
    simulated?.let { egg -> EggSimulatorDialog(egg, playClip, onSound, onDismiss = { simulated = null }) }
    val playing = (uiState as? FoundUiState.Ready)?.games?.firstOrNull { it.day == playingDay }
    playing?.let { game -> GameReplayDialog(game, reducedMotion, onSound, onDismiss = { playingDay = null }) }
}

@Composable
private fun GamesHeader(empty: Boolean, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Garland(Modifier.width(96.dp), swags = 2)
        Text(
            stringResource(R.string.found_games_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(if (empty) R.string.found_games_empty else R.string.found_games_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun FoundPreview() {
    AdvientoTheme {
        FoundScreen(
            FoundUiState.Ready(
                EasterEggId.entries.mapIndexed { i, id -> FoundItem(id, i % 2 == 0) },
                listOf(
                    ReplayGame(2, DayHint.Puzzle(PuzzleGame.Swap, 1, "Caja"), revealed = true),
                    ReplayGame(3, DayHint.Hangman("GATO", "Maúlla", "Cama"), revealed = false),
                ),
            ),
            playClip = { SilentClipSession(0) },
            onSound = {},
        )
    }
}
