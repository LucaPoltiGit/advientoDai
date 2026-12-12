package com.adviento.calendario.ui.screens.platformer

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Juego del 16: pantalla horizontal y sin barras del sistema mientras está abierto. */
@Composable
fun PlatformerNavigation(onBack: () -> Unit) {
    val viewModel: PlatformerViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LandscapeFullScreen()
    BackHandler(enabled = uiState is PlatformerUiState.Playing) { viewModel.onChangeCharacter() }
    PlatformerScreen(
        uiState = uiState,
        actions = PlatformerActions(
            onPick = viewModel::onCharacterPicked,
            onSelectLevel = viewModel::onLevelSelected,
            onFrame = viewModel::onFrame,
            onLeft = viewModel::onLeft,
            onRight = viewModel::onRight,
            onJump = viewModel::onJump,
            onAttack = viewModel::onAttack,
            onRestart = viewModel::onRestart,
            onChangeCharacter = viewModel::onChangeCharacter,
            onExit = onBack,
        ),
    )
}

@Composable
private fun LandscapeFullScreen() {
    val activity = LocalContext.current.findActivity() ?: return
    DisposableEffect(activity) {
        val previous = activity.requestedOrientation
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
            activity.requestedOrientation = previous
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
