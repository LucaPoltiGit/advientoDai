package com.adviento.calendario.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Pantallas horizontales abiertas y la orientación de antes de la primera. Al pasar de una a otra
 * (de la máquina a la casa) la nueva entra antes de que se cierre la anterior: solo se devuelven las
 * barras y la orientación cuando se cierra la última.
 */
private object LandscapeHolders {
    var count = 0
    var previousOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
}

/** Pone la pantalla horizontal y sin barras del sistema mientras está en pantalla; al salir las devuelve. */
@Composable
fun LandscapeFullScreen() {
    val activity = LocalContext.current.findActivity() ?: return
    DisposableEffect(activity) {
        if (LandscapeHolders.count++ == 0) LandscapeHolders.previousOrientation = activity.requestedOrientation
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            if (--LandscapeHolders.count == 0) {
                controller.show(WindowInsetsCompat.Type.systemBars())
                activity.requestedOrientation = LandscapeHolders.previousOrientation
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
