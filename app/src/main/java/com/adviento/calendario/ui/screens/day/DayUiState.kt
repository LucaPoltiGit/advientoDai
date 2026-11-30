package com.adviento.calendario.ui.screens.day

import com.adviento.calendario.domain.repository.VideoState

import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.model.DayProgress

sealed interface DayUiState {
    data object Loading : DayUiState
    data class ContentError(val reason: String) : DayUiState
    data object StorageError : DayUiState
    data class Locked(val day: Int) : DayUiState
    data class Ready(
        val day: AdventDay,
        val progress: DayProgress,
        val codeInput: String,
        val wrongCode: Boolean,
        val celebrating: Boolean,
        val vouchersSpinning: Boolean,
        val saveFailed: Boolean,
        val video: VideoState? = null,
    ) : DayUiState
}
