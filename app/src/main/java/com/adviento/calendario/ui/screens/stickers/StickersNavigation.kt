package com.adviento.calendario.ui.screens.stickers

import android.app.Activity
import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer
import com.adviento.calendario.BuildConfig
import com.adviento.calendario.stickers.WhatsAppStickerContract

@Composable
fun StickersNavigation(container: AppContainer) {
    val context = LocalContext.current
    val viewModel: StickersViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                StickersViewModel(
                    container.contentRepository,
                    container.calendar.progressRepository,
                    container.stickerInspector,
                    whatsAppInstalled = { WhatsAppStickerContract.isWhatsAppInstalled(context.applicationContext) },
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        viewModel.onAddResult(
            if (result.resultCode == Activity.RESULT_OK) StickersMessage.Added else StickersMessage.Cancelled,
        )
    }
    val request = (uiState as? StickersUiState.Ready)?.addRequest
    LaunchedEffect(request) {
        if (request == null) return@LaunchedEffect
        viewModel.onAddRequestHandled()
        try {
            launcher.launch(
                WhatsAppStickerContract.enablePackIntent(BuildConfig.APPLICATION_ID, request.packId, request.packName),
            )
        } catch (_: ActivityNotFoundException) {
            viewModel.onAddResult(StickersMessage.WhatsAppMissing)
        }
    }
    StickersScreen(uiState, onAddPack = viewModel::onAddPack, onMessageShown = viewModel::onMessageShown)
}
