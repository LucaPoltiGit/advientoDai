package com.adviento.calendario.ui.screens.stickers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.stickers.StickerProblem
import com.adviento.calendario.ui.components.EmptyState
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.components.ScreenHeader
import com.adviento.calendario.ui.screens.stickers.components.PackCard
import com.adviento.calendario.ui.screens.stickers.components.StickerThumb
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun StickersScreen(
    uiState: StickersUiState,
    onAddPack: (String) -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        StickersUiState.Loading -> Unit
        is StickersUiState.ContentError -> MessagePanel(
            stringResource(R.string.content_error_title),
            stringResource(R.string.content_error_body, uiState.reason),
            modifier,
        )
        StickersUiState.StorageError -> MessagePanel(
            stringResource(R.string.storage_error_title),
            stringResource(R.string.storage_error_body),
            modifier,
        )
        is StickersUiState.Ready -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ScreenHeader(
                        stringResource(R.string.stickers_title),
                        pluralStringResource(R.plurals.stickers_count, uiState.collected.size, uiState.collected.size),
                    )
                }
                if (uiState.collected.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) { EmptyState(stringResource(R.string.stickers_empty)) }
                }
                items(uiState.collected, key = { it.asset }) { StickerThumb(it) }
                uiState.packs.forEach { pack ->
                    item(span = { GridItemSpan(maxLineSpan) }, key = pack.id) {
                        PackCard(pack, uiState.whatsAppInstalled, onAdd = { onAddPack(pack.id) })
                    }
                }
            }
            uiState.message?.let { message ->
                AlertDialog(
                    onDismissRequest = onMessageShown,
                    shape = MaterialTheme.shapes.large,
                    text = { Text(stringResource(message.text())) },
                    confirmButton = { TextButton(onClick = onMessageShown) { Text(stringResource(R.string.understood)) } },
                )
            }
        }
    }
}

private fun StickersMessage.text(): Int = when (this) {
    StickersMessage.Added -> R.string.stickers_added
    StickersMessage.Cancelled -> R.string.stickers_cancelled
    StickersMessage.WhatsAppMissing -> R.string.stickers_whatsapp_missing
    StickersMessage.AddFailed -> R.string.stickers_add_failed
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun StickersPreview() {
    AdvientoTheme {
        StickersScreen(
            StickersUiState.Ready(
                collected = (1..5).map { CollectedSticker(it, "s$it", "Sticker $it") },
                packs = listOf(
                    PackStatus("a", "Adviento", 5, 0, listOf(StickerProblem.Missing("stickers/tray.png"))),
                ),
                whatsAppInstalled = true,
                addRequest = null,
                message = null,
            ),
            {},
            {},
        )
    }
}
