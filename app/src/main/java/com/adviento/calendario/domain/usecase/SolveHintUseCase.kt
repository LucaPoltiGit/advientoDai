package com.adviento.calendario.domain.usecase

import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.time.AppClock

/** Guarda que se resolvió la pista del día (ahorcado, puzzle o pista extra de la adivinanza). */
class SolveHintUseCase(
    private val progressRepository: ProgressRepository,
    private val clock: AppClock,
) {
    /** `true` si quedó resuelta ahora; `false` si la puerta sigue cerrada o ya estaba resuelta. */
    suspend operator fun invoke(day: Int): Boolean {
        var solved = false
        progressRepository.update { progress ->
            val current = progress.day(day)
            if (!current.isOpened || current.isHintSolved) {
                progress
            } else {
                solved = true
                progress.with(day, current.copy(hintSolvedAt = clock.now()))
            }
        }
        return solved
    }

    /** Solo para el Tester: deja la pista del día sin resolver. */
    suspend fun clear(day: Int) {
        progressRepository.update { progress ->
            val current = progress.day(day)
            if (current.isHintSolved) progress.with(day, current.copy(hintSolvedAt = null)) else progress
        }
    }
}
