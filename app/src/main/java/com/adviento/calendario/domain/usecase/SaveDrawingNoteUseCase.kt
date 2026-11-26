package com.adviento.calendario.domain.usecase

import com.adviento.calendario.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.first

/** Nota del Álbum; solo existe para dibujos revelados. Una nota en blanco se borra. */
class SaveDrawingNoteUseCase(private val progressRepository: ProgressRepository) {
    suspend operator fun invoke(day: Int, note: String): Boolean {
        if (!progressRepository.progress.first().day(day).isRevealed) return false
        val clean = note.trim().ifEmpty { null }
        progressRepository.update { progress ->
            val current = progress.day(day)
            if (current.isRevealed) progress.with(day, current.copy(note = clean)) else progress
        }
        return true
    }
}
