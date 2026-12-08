package com.adviento.calendario.ui.screens.drawing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.DayVideoRepository
import com.adviento.calendario.domain.usecase.DayVideoPlayback
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.usecase.SaveDrawingNoteUseCase
import com.adviento.calendario.domain.usecase.SetDrawingPhotoUseCase
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DrawingViewModel(
    private val day: Int,
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    private val saveNote: SaveDrawingNoteUseCase,
    private val setPhoto: SetDrawingPhotoUseCase,
    dayVideos: DayVideoRepository,
) : ViewModel() {

    /** `draft` nulo: se muestra la nota guardada tal cual. */
    private data class Form(val draft: String? = null, val saveFailed: Boolean = false)

    private val form = MutableStateFlow(Form())
    private val video = DayVideoPlayback(viewModelScope, dayVideos, day)

    val uiState: StateFlow<DrawingUiState> = combine(
        flow { emit(contentRepository.load()) },
        progressRepository.progress,
        form,
        video.state,
    ) { content, progress, form, video ->
        val dayProgress = progress.day(day)
        when {
            content is ContentResult.Invalid -> DrawingUiState.ContentError(content.reason)
            !dayProgress.isRevealed -> DrawingUiState.NotAvailable(day)
            content is ContentResult.Ready -> {
                val drawing = content.calendar.day(day).drawing
                val saved = dayProgress.note.orEmpty()
                val draft = form.draft ?: saved
                DrawingUiState.Ready(
                    day = day,
                    title = drawing.title,
                    asset = drawing.asset,
                    noteDraft = draft,
                    hasUnsavedNote = draft.trim() != saved,
                    photoUri = dayProgress.photoUri,
                    saveFailed = form.saveFailed,
                    video = video,
                )
            }
            else -> DrawingUiState.Loading
        }
    }.catch { error ->
        if (error is IOException) emit(DrawingUiState.StorageError) else throw error
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DrawingUiState.Loading)

    fun onNoteChanged(note: String) = form.update { it.copy(draft = note) }

    fun onNoteSaved() {
        val note = (uiState.value as? DrawingUiState.Ready)?.noteDraft ?: return
        launchWrite {
            saveNote(day, note)
            form.update { it.copy(draft = null) }
        }
    }

    fun onPhotoPicked(uri: String) = launchWrite { setPhoto(day, uri) }

    fun onPhotoRemoved() = launchWrite { setPhoto(day, null) }

    fun onPlayVideo() = video.play()

    fun onReloadVideo() = video.reload()

    fun onVideoClosed() = video.close()

    private fun launchWrite(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                form.update { it.copy(saveFailed = false) }
                block()
            } catch (_: IOException) {
                form.update { it.copy(saveFailed = true) }
            }
        }
    }
}
