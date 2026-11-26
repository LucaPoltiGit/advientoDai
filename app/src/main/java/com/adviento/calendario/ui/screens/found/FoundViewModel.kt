package com.adviento.calendario.ui.screens.found

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.EasterEggRepository
import com.adviento.calendario.model.EasterEggId
import java.io.IOException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class FoundViewModel(repository: EasterEggRepository) : ViewModel() {
    val uiState: StateFlow<FoundUiState> = repository.state
        .map { state -> FoundUiState.Ready(EasterEggId.entries.map { FoundItem(it, it in state.found) }) as FoundUiState }
        .catch { error -> if (error is IOException) emit(FoundUiState.StorageError) else throw error }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FoundUiState.Loading)
}
