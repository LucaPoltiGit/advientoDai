package com.adviento.calendario.ui.screens.hintgames

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.PuzzleGame
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.EmptyState
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.components.ScreenHeader
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.screens.hintgames.components.GameCard
import com.adviento.calendario.ui.screens.hintgames.components.GameReplayDialog
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

/** Lista de los ahorcados y puzzles de las puertas ya abiertas. */
@Composable
fun HintGamesScreen(
    uiState: HintGamesUiState,
    onOpenMenu: () -> Unit,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        HintGamesUiState.Loading -> Unit
        HintGamesUiState.StorageError -> MessagePanel(
            stringResource(R.string.storage_error_title),
            stringResource(R.string.storage_error_body),
            modifier,
        )
        is HintGamesUiState.ContentError -> MessagePanel(
            stringResource(R.string.content_error_title),
            stringResource(R.string.content_error_body, uiState.reason),
            modifier,
        )
        is HintGamesUiState.Ready -> HintGamesContent(uiState.games, onOpenMenu, onSound, modifier)
    }
}

@Composable
private fun HintGamesContent(
    games: List<ReplayGame>,
    onOpenMenu: () -> Unit,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier,
) {
    var playingDay by rememberSaveable { mutableStateOf<Int?>(null) }
    val reducedMotion = rememberReducedMotion()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        item {
            ScreenHeader(
                stringResource(R.string.hint_games_title),
                stringResource(R.string.hint_games_subtitle),
                onOpenMenu,
                Modifier.padding(bottom = Spacing.sm),
            )
        }
        if (games.isEmpty()) item { EmptyState(stringResource(R.string.hint_games_empty)) }
        items(games, key = { it.day }) { game -> GameCard(game, onPlay = { playingDay = game.day }) }
    }
    games.firstOrNull { it.day == playingDay }?.let { game ->
        GameReplayDialog(game, reducedMotion, onSound, onDismiss = { playingDay = null })
    }
}

@Preview(showBackground = true)
@Composable
private fun HintGamesPreview() {
    AdvientoTheme {
        HintGamesScreen(
            HintGamesUiState.Ready(
                listOf(
                    ReplayGame(2, DayHint.Puzzle(PuzzleGame.Swap, 1, "Caja"), revealed = true),
                    ReplayGame(3, DayHint.Hangman("GATO", "Maúlla", "Cama"), revealed = false),
                ),
            ),
            onOpenMenu = {},
            onSound = {},
        )
    }
}
