package com.adviento.calendario.ui.screens.album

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
import com.adviento.calendario.core.constants.LAST_DAY
import com.adviento.calendario.ui.components.EmptyState
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.components.ScreenHeader
import com.adviento.calendario.ui.screens.album.components.DrawingTile
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun AlbumScreen(uiState: AlbumUiState, onOpenMenu: () -> Unit,
    onOpenDrawing: (Int) -> Unit, modifier: Modifier = Modifier) {
    when (uiState) {
        AlbumUiState.Loading -> Unit
        is AlbumUiState.ContentError -> MessagePanel(
            stringResource(R.string.content_error_title),
            stringResource(R.string.content_error_body, uiState.reason),
            modifier,
        )
        AlbumUiState.StorageError -> MessagePanel(
            stringResource(R.string.storage_error_title),
            stringResource(R.string.storage_error_body),
            modifier,
        )
        is AlbumUiState.Ready -> LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ScreenHeader(
                    stringResource(R.string.album_title),
                    pluralStringResource(R.plurals.album_count, uiState.drawings.size, uiState.drawings.size, LAST_DAY),
                    onOpenMenu,
                )
            }
            if (uiState.drawings.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) { EmptyState(stringResource(R.string.album_empty)) }
            }
            items(uiState.drawings, key = { it.day }) { DrawingTile(it, onClick = { onOpenDrawing(it.day) }) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlbumPreview() {
    AdvientoTheme {
        AlbumScreen(
            AlbumUiState.Ready(
                listOf(
                    AlbumDrawing(1, "Estrella", "", hasNote = true, hasPhoto = false),
                    AlbumDrawing(2, "Mate", "", hasNote = false, hasPhoto = true),
                ),
            ),
            onOpenMenu = {},
            onOpenDrawing = {},
        )
    }
}
