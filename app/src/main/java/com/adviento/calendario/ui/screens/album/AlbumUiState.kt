package com.adviento.calendario.ui.screens.album

sealed interface AlbumUiState {
    data object Loading : AlbumUiState
    data class ContentError(val reason: String) : AlbumUiState
    data object StorageError : AlbumUiState
    data class Ready(val drawings: List<AlbumDrawing>) : AlbumUiState
}

data class AlbumDrawing(
    val day: Int,
    val title: String,
    val asset: String,
    val hasNote: Boolean,
    val hasPhoto: Boolean,
)
