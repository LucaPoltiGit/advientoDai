package com.adviento.calendario.domain.usecase

import com.adviento.calendario.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.first

/** Foto del Álbum; solo para dibujos revelados. Con `null` se quita. */
class SetDrawingPhotoUseCase(private val progressRepository: ProgressRepository) {
    suspend operator fun invoke(day: Int, photoUri: String?): Boolean {
        if (!progressRepository.progress.first().day(day).isRevealed) return false
        progressRepository.update { progress ->
            val current = progress.day(day)
            if (current.isRevealed) progress.with(day, current.copy(photoUri = photoUri)) else progress
        }
        return true
    }
}
