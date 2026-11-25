package com.adviento.calendario.domain.usecase

import com.adviento.calendario.core.helper.normalizeCode
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.time.AppClock
import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.model.PhysicalGift
import kotlinx.coroutines.flow.first

sealed interface ValidateCodeResult {
    data class Revealed(val gift: PhysicalGift?) : ValidateCodeResult
    data object AlreadyRevealed : ValidateCodeResult
    data object WrongCode : ValidateCodeResult
    data object DoorClosed : ValidateCodeResult
}

class ValidateCodeUseCase(
    private val progressRepository: ProgressRepository,
    private val clock: AppClock,
) {
    suspend operator fun invoke(day: AdventDay, input: String): ValidateCodeResult {
        val current = progressRepository.progress.first().day(day.day)
        if (!current.isOpened) return ValidateCodeResult.DoorClosed
        if (current.isRevealed) return ValidateCodeResult.AlreadyRevealed
        if (normalizeCode(input) != normalizeCode(day.code)) return ValidateCodeResult.WrongCode

        progressRepository.update { progress ->
            val latest = progress.day(day.day)
            // Entre la lectura y la escritura pudo haber un reseteo o una validación.
            if (!latest.isOpened || latest.isRevealed) {
                progress
            } else {
                progress.with(day.day, latest.copy(codeValidatedAt = clock.now()))
            }
        }
        return ValidateCodeResult.Revealed(day.gift)
    }
}
