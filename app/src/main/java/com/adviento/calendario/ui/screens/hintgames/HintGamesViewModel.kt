package com.adviento.calendario.ui.screens.hintgames

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayHint
import java.io.IOException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class HintGamesViewModel(content: ContentRepository, progress: ProgressRepository) : ViewModel() {
    val uiState: StateFlow<HintGamesUiState> = combine(
        flow { emit(content.load()) },
        progress.progress,
    ) { calendar, advent ->
        when (calendar) {
            is ContentResult.Invalid -> HintGamesUiState.ContentError(calendar.reason)
            is ContentResult.Ready -> HintGamesUiState.Ready(replayGames(calendar, advent))
        }
    }
        .catch { error -> if (error is IOException) emit(HintGamesUiState.StorageError) else throw error }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HintGamesUiState.Loading)

    /** Los ahorcados y puzzles de las puertas abiertas, en orden de día; las adivinanzas no son juegos. */
    private fun replayGames(content: ContentResult.Ready, advent: AdventProgress): List<ReplayGame> =
        content.calendar.days
            .filter { advent.day(it.day).isOpened && it.hint !is DayHint.Riddle }
            .sortedBy { it.day }
            .map { ReplayGame(it.day, it.hint, advent.day(it.day).isRevealed) }
}
