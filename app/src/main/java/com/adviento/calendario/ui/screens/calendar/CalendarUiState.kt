package com.adviento.calendario.ui.screens.calendar

import com.adviento.calendario.ui.components.DoorStatus

sealed interface CalendarUiState {
    data object Loading : CalendarUiState
    data class ContentError(val reason: String) : CalendarUiState
    data object StorageError : CalendarUiState
    data class Ready(
        val doors: List<CalendarDoor>,
        val soundEnabled: Boolean,
        val usingTesterData: Boolean,
        val lockedNotice: LockedNotice?,
        val notificationPromptDismissed: Boolean,
        val notificationPermissionAsked: Boolean,
        val notificationsEnabled: Boolean,
    ) : CalendarUiState
}

data class CalendarDoor(val day: Int, val status: DoorStatus)

sealed interface LockedNotice {
    val day: Int

    /** Falta al menos un día: se indica la fecha. */
    data class OnDate(override val day: Int) : LockedNotice

    /** Falta menos de un día: se indica cuánto. */
    data class InTime(override val day: Int, val hours: Int, val minutes: Int) : LockedNotice
}
