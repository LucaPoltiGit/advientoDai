package com.adviento.calendario.ui.screens.tester

import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.ui.components.DoorStatus

sealed interface TesterUiState {
    data object Loading : TesterUiState
    data class ContentError(val reason: String) : TesterUiState
    data object StorageError : TesterUiState
    data class Ready(
        val simulatedDay: Int?,
        val useInApp: Boolean,
        val doors: List<TesterDoor>,
        val selected: TesterDay,
        val codeInput: String,
        val feedback: TesterFeedback?,
    ) : TesterUiState
}

data class TesterDoor(val day: Int, val status: DoorStatus)

data class TesterDay(val day: AdventDay, val progress: DayProgress, val isForced: Boolean)

enum class TesterFeedback {
    DoorOpened,
    DoorAlreadyOpen,
    DoorLocked,
    DoorClosed,
    WrongCode,
    Revealed,
    RevealedWithGift,
    AlreadyRevealed,
    ResetDone,
    StorageFailed,
}
