package com.adviento.calendario.ui.screens.drawing

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer

@Composable
fun DrawingNavigation(container: AppContainer, day: Int, onBack: () -> Unit) {
    val viewModel: DrawingViewModel = viewModel(
        key = "drawing-$day",
        factory = viewModelFactory {
            initializer {
                DrawingViewModel(
                    day,
                    container.contentRepository,
                    container.calendar.progressRepository,
                    container.calendar.saveDrawingNote,
                    container.calendar.setDrawingPhoto,
                    container.dayVideos,
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val resolver = LocalContext.current.contentResolver
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            // Sin permiso persistente la foto deja de verse al reiniciar; si el sistema no lo da, se usa igual.
            try {
                resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // El selector de fotos de algunas versiones no ofrece permisos persistentes.
            }
            viewModel.onPhotoPicked(uri.toString())
        }
    }
    DrawingScreen(
        uiState = uiState,
        actions = DrawingActions(
            onBack = onBack,
            onNoteChanged = viewModel::onNoteChanged,
            onNoteSaved = viewModel::onNoteSaved,
            onPickPhoto = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onPhotoRemoved = viewModel::onPhotoRemoved,
            onPlayVideo = viewModel::onPlayVideo,
            onReloadVideo = viewModel::onReloadVideo,
            onVideoClosed = viewModel::onVideoClosed,
        ),
    )
}
