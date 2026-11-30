package com.adviento.calendario.ui.screens.drawing

import com.adviento.calendario.domain.repository.VideoState

sealed interface DrawingUiState {
    data object Loading : DrawingUiState
    data class ContentError(val reason: String) : DrawingUiState
    data object StorageError : DrawingUiState
    data class NotAvailable(val day: Int) : DrawingUiState
    data class Ready(
        val day: Int,
        val title: String,
        val asset: String,
        val noteDraft: String,
        val hasUnsavedNote: Boolean,
        val photoUri: String?,
        val saveFailed: Boolean,
        val video: VideoState? = null,
    ) : DrawingUiState
}
