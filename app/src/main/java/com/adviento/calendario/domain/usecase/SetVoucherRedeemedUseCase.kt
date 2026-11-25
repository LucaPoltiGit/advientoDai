package com.adviento.calendario.domain.usecase

import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.time.AppClock
import kotlinx.coroutines.flow.first

class SetVoucherRedeemedUseCase(
    private val progressRepository: ProgressRepository,
    private val clock: AppClock,
) {
    /** Devuelve `false` si la puerta todavía no se abrió. */
    suspend operator fun invoke(day: Int, redeemed: Boolean): Boolean {
        if (!progressRepository.progress.first().day(day).isOpened) return false

        progressRepository.update { progress ->
            val current = progress.day(day)
            val redeemedAt = if (redeemed) current.voucherRedeemedAt ?: clock.now() else null
            if (current.isOpened) progress.with(day, current.copy(voucherRedeemedAt = redeemedAt)) else progress
        }
        return true
    }
}
