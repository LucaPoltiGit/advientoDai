package com.adviento.calendario.ui.screens.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.screens.calendar.components.CalendarDoorGrid
import com.adviento.calendario.ui.screens.calendar.components.CalendarHeader
import com.adviento.calendario.ui.screens.calendar.components.LockedNoticeDialog
import com.adviento.calendario.ui.screens.calendar.components.NotificationPromptCard
import com.adviento.calendario.ui.screens.calendar.components.TesterDataBanner
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

data class CalendarActions(
    val onOpenDay: (Int) -> Unit = {},
    val onLockedDoorClick: (Int) -> Unit = {},
    val onNoticeDismissed: () -> Unit = {},
    val onSoundToggled: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    val onOpenTester: (() -> Unit)? = null,
    val onEnableNotifications: () -> Unit = {},
    val onDismissNotificationPrompt: () -> Unit = {},
)

@Composable
fun CalendarScreen(
    uiState: CalendarUiState,
    actions: CalendarActions,
    modifier: Modifier = Modifier,
    showNotificationPrompt: Boolean = false,
) {
    when (uiState) {
        CalendarUiState.Loading -> Unit
        is CalendarUiState.ContentError -> MessagePanel(
            title = stringResource(R.string.content_error_title),
            body = stringResource(R.string.content_error_body, uiState.reason),
            modifier = modifier,
        )
        CalendarUiState.StorageError -> MessagePanel(
            title = stringResource(R.string.storage_error_title),
            body = stringResource(R.string.storage_error_body),
            modifier = modifier,
        )
        is CalendarUiState.Ready -> CalendarContent(uiState, actions, showNotificationPrompt, modifier)
    }
}

@Composable
private fun CalendarContent(
    state: CalendarUiState.Ready,
    actions: CalendarActions,
    showNotificationPrompt: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.md, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        CalendarHeader(state.soundEnabled, actions.onSoundToggled, actions.onOpenSettings, actions.onOpenTester)
        if (state.usingTesterData) TesterDataBanner()
        if (showNotificationPrompt) {
            NotificationPromptCard(actions.onEnableNotifications, actions.onDismissNotificationPrompt)
        }
        CalendarDoorGrid(
            doors = state.doors,
            onOpenDay = actions.onOpenDay,
            onLockedDoorClick = actions.onLockedDoorClick,
        )
    }
    state.lockedNotice?.let { LockedNoticeDialog(it, actions.onNoticeDismissed) }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun CalendarPreview() {
    AdvientoTheme {
        CalendarScreen(
            uiState = CalendarUiState.Ready(
                doors = (1..24).map {
                    CalendarDoor(
                        it,
                        when {
                            it < 3 -> DoorStatus.Revealed
                            it < 5 -> DoorStatus.Opened
                            it == 5 -> DoorStatus.Available
                            else -> DoorStatus.Locked
                        },
                    )
                },
                soundEnabled = true,
                usingTesterData = true,
                lockedNotice = null,
                notificationPromptDismissed = false,
                notificationPermissionAsked = false,
                notificationsEnabled = true,
            ),
            actions = CalendarActions(onOpenTester = {}),
            showNotificationPrompt = true,
        )
    }
}
