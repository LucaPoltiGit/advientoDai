package com.adviento.calendario.ui.components

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

class NotificationPermission(val granted: Boolean, val request: () -> Unit)

/**
 * Estado del permiso de avisos, revisado al volver a la app. La primera vez pide el permiso;
 * después de un rechazo el sistema ya no muestra el pedido, así que se abren los ajustes.
 */
@Composable
fun rememberNotificationPermission(
    isGranted: () -> Boolean,
    alreadyAsked: Boolean,
    onAsked: () -> Unit,
): NotificationPermission {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(isGranted()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = isGranted() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = isGranted()
    }
    return NotificationPermission(granted) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !alreadyAsked) {
            onAsked()
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            context.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
            )
        }
    }
}
