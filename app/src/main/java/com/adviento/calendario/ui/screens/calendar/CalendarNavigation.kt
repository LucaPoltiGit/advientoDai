package com.adviento.calendario.ui.screens.calendar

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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer

@Composable
fun CalendarNavigation(
    container: AppContainer,
    onOpenDay: (Int) -> Unit,
    onOpenTester: (() -> Unit)?,
) {
    val context = LocalContext.current
    val viewModel: CalendarViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                CalendarViewModel(
                    contentRepository = container.contentRepository,
                    progressRepository = container.calendar.progressRepository,
                    doorAccess = container.calendar.doorAccess,
                    appSettingsRepository = container.appSettingsRepository,
                    usingTesterData = container.usingTesterData,
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // El permiso puede cambiar desde los ajustes del sistema: se vuelve a mirar al volver a la app.
    var canNotify by remember { mutableStateOf(container.doorNotifier.canNotify()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { canNotify = container.doorNotifier.canNotify() }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        canNotify = container.doorNotifier.canNotify()
    }
    val ready = uiState as? CalendarUiState.Ready
    val showPrompt = ready != null && !canNotify && !ready.notificationPromptDismissed &&
        container.unlockAlarms.hasUpcoming()

    CalendarScreen(
        uiState = uiState,
        showNotificationPrompt = showPrompt,
        actions = CalendarActions(
            onOpenDay = onOpenDay,
            onLockedDoorClick = viewModel::onLockedDoorClick,
            onNoticeDismissed = viewModel::onNoticeDismissed,
            onSoundToggled = viewModel::onSoundToggled,
            onOpenTester = onOpenTester,
            onEnableNotifications = {
                val firstTime = ready?.notificationPermissionAsked == false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && firstTime) {
                    viewModel.onNotificationPermissionRequested()
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    // Después de un rechazo, el sistema ya no muestra el pedido: solo queda ir a los ajustes.
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                    )
                }
            },
            onDismissNotificationPrompt = viewModel::onNotificationPromptDismissed,
        ),
    )
}
