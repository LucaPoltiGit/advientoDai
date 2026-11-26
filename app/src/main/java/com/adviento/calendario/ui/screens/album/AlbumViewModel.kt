package com.adviento.calendario.ui.screens.album

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.ProgressRepository
import java.io.IOException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class AlbumViewModel(contentRepository: ContentRepository, progressRepository: ProgressRepository) : ViewModel() {

    val uiState: StateFlow<AlbumUiState> = combine(
        flow { emit(contentRepository.load()) },
        progressRepository.progress,
    ) { content, progress ->
        when (content) {
            is ContentResult.Invalid -> AlbumUiState.ContentError(content.reason)
            is ContentResult.Ready -> AlbumUiState.Ready(
                content.calendar.days
                    .sortedBy { it.day }
                    .filter { progress.day(it.day).isRevealed }
                    .map {
                        val day = progress.day(it.day)
                        AlbumDrawing(it.day, it.drawing.title, it.drawing.asset, day.note != null, day.photoUri != null)
                    },
            )
        }
    }.catch { error ->
        if (error is IOException) emit(AlbumUiState.StorageError) else throw error
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AlbumUiState.Loading)
}
