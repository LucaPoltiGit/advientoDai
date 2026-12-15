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
    onOpenMenu: () -> Unit,
    playClip: ClipPlayer,
    onSound: (SoundEffect) -> Unit,
    modifier: Modifier = Modifier,
) {
    var simulated by rememberSaveable { mutableStateOf<EasterEggId?>(null) }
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
                    onOpenMenu,
                )
            }
            items(uiState.items, key = { it.id }) { item -> FoundCard(item, onOpen = { simulated = item.id }) }
        }
    }
    simulated?.let { egg -> EggSimulatorDialog(egg, playClip, onSound, onDismiss = { simulated = null }) }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun FoundPreview() {
    AdvientoTheme {
        FoundScreen(
            FoundUiState.Ready(
                EasterEggId.entries.mapIndexed { i, id -> FoundItem(id, i % 2 == 0) },
            ),
            onOpenMenu = {},
            playClip = { SilentClipSession(0) },
            onSound = {},
        )
    }
}
