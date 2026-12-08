package com.adviento.calendario.ui.screens.drawing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.domain.repository.VideoState
import com.adviento.calendario.ui.components.AppImage
import com.adviento.calendario.ui.components.DrawingPlaceholder
import com.adviento.calendario.ui.components.ImageSource
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.components.video.DayVideoButton
import com.adviento.calendario.ui.components.video.VideoPlayerDialog
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing

data class DrawingActions(
    val onBack: () -> Unit = {},
    val onNoteChanged: (String) -> Unit = {},
    val onNoteSaved: () -> Unit = {},
    val onPickPhoto: () -> Unit = {},
    val onPhotoRemoved: () -> Unit = {},
    val onPlayVideo: () -> Unit = {},
    val onReloadVideo: () -> Unit = {},
    val onVideoClosed: () -> Unit = {},
)

@Composable
fun DrawingScreen(uiState: DrawingUiState, actions: DrawingActions, modifier: Modifier = Modifier) {
    when (uiState) {
        DrawingUiState.Loading -> Unit
        is DrawingUiState.ContentError -> MessagePanel(
            stringResource(R.string.content_error_title),
            stringResource(R.string.content_error_body, uiState.reason),
            modifier,
        )
        DrawingUiState.StorageError -> MessagePanel(
            stringResource(R.string.storage_error_title),
            stringResource(R.string.storage_error_body),
            modifier,
        )
        is DrawingUiState.NotAvailable -> MessagePanel(
            stringResource(R.string.drawing_unavailable_title),
            stringResource(R.string.drawing_unavailable_body),
            modifier,
        )
        is DrawingUiState.Ready -> DrawingContent(uiState, actions, modifier)
    }
}

@Composable
private fun DrawingContent(state: DrawingUiState.Ready, actions: DrawingActions, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.sm, end = Spacing.md, top = Spacing.sm, bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = actions.onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
            }
            Column {
                Text(state.title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    stringResource(R.string.tester_simulated_day, state.day),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Column(Modifier.padding(start = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            AppImage(
                source = ImageSource.Asset(state.asset),
                contentDescription = state.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(MaterialTheme.shapes.large),
            ) { DrawingPlaceholder(state.title, stringResource(R.string.drawing_placeholder)) }
            DayVideoButton(state.video, actions.onPlayVideo, actions.onReloadVideo)
            NoteCard(state, actions)
            PhotoCard(state, actions)
            if (state.saveFailed) {
                Text(stringResource(R.string.feedback_storage), color = MaterialTheme.colorScheme.error)
            }
        }
    }
    (state.video as? VideoState.Ready)?.let { VideoPlayerDialog(it.path, actions.onVideoClosed) }
}

@Composable
private fun NoteCard(state: DrawingUiState.Ready, actions: DrawingActions) {
    SectionCard {
        Text(
            stringResource(R.string.drawing_note_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
        OutlinedTextField(
            value = state.noteDraft,
            onValueChange = actions.onNoteChanged,
            placeholder = { Text(stringResource(R.string.drawing_note_hint)) },
            shape = ButtonShape,
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = actions.onNoteSaved,
            enabled = state.hasUnsavedNote,
            shape = ButtonShape,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Spacing.touchTarget),
        ) {
            Text(stringResource(if (state.hasUnsavedNote) R.string.drawing_note_save else R.string.drawing_note_saved))
        }
    }
}

@Composable
private fun PhotoCard(state: DrawingUiState.Ready, actions: DrawingActions) {
    SectionCard {
        Text(
            stringResource(R.string.drawing_photo_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
        val photo = state.photoUri
        if (photo == null) {
            Text(stringResource(R.string.drawing_photo_hint), style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(
                onClick = actions.onPickPhoto,
                shape = ButtonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Spacing.touchTarget),
            ) { Text(stringResource(R.string.drawing_photo_add)) }
        } else {
            AppImage(
                source = ImageSource.Content(photo),
                contentDescription = stringResource(R.string.drawing_photo_title),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(MaterialTheme.shapes.medium),
            ) { DrawingPlaceholder(stringResource(R.string.drawing_photo_missing), hint = null) }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedButton(onClick = actions.onPickPhoto, shape = ButtonShape, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.drawing_photo_change))
                }
                TextButton(onClick = actions.onPhotoRemoved, shape = ButtonShape, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.drawing_photo_remove), color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun DrawingPreview() {
    AdvientoTheme {
        DrawingScreen(DrawingUiState.Ready(3, "Nube", "", "Una siesta larguísima", true, null, false), DrawingActions())
    }
}
