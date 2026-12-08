package com.adviento.calendario.ui.screens.found

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.EasterEggRepository
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.EasterEggId
import java.io.IOException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class FoundViewModel(
    eggs: EasterEggRepository,
    content: ContentRepository,
    progress: ProgressRepository,
) : ViewModel() {
    val uiState: StateFlow<FoundUiState> = combine(
        eggs.state,
        flow { emit(content.load()) },
        progress.progress,
    ) { eggState, calendar, advent ->
        FoundUiState.Ready(
            items = EasterEggId.entries.map { FoundItem(it, it in eggState.found) },
            games = (calendar as? ContentResult.Ready)?.let { replayGames(it, advent) }.orEmpty(),
        ) as FoundUiState
    }
        .catch { error -> if (error is IOException) emit(FoundUiState.StorageError) else throw error }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FoundUiState.Loading)

    /** Los ahorcados y puzzles de las puertas abiertas, en orden de día; las adivinanzas no son juegos. */
    private fun replayGames(content: ContentResult.Ready, advent: AdventProgress): List<ReplayGame> =
        content.calendar.days
            .filter { advent.day(it.day).isOpened && it.hint !is DayHint.Riddle }
            .sortedBy { it.day }
            .map { ReplayGame(it.day, it.hint, advent.day(it.day).isRevealed) }
}
