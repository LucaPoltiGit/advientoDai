package com.adviento.calendario.ui.screens.calendar

import com.adviento.calendario.model.EasterEggId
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
        /** El easter egg de esta apertura de la app, si ya se sorteó. */
        val easterEgg: EasterEggId?,
        /** Cambia cada vez que el Tester elige un easter egg: lo rearma y baja hasta él. */
        val easterEggForcedTimes: Int = 0,
        /** El gatito uiiai ya se tocó alguna vez y aparece bailando. */
        val uiiaiActivated: Boolean = false,
    ) : CalendarUiState
}

data class CalendarDoor(val day: Int, val status: DoorStatus)

sealed interface LockedNotice {
    val day: Int

    /** Falta al menos un día: se indica la fecha. */
    data class OnDate(override val day: Int) : LockedNotice

    /** Falta menos de un día: se indica cuánto. */
    data class InTime(override val day: Int, val hours: Int, val minutes: Int) : LockedNotice

    /** Varios toques seguidos sobre una puerta bloqueada; [variant] elige la frase. */
    data class Impatient(override val day: Int, val variant: Int) : LockedNotice
}
