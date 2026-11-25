package com.adviento.calendario.domain.usecase

import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.time.AppClock
import com.adviento.calendario.domain.time.DoorAccess
import kotlinx.coroutines.flow.first

enum class OpenDoorResult { Opened, AlreadyOpen, Locked }

class OpenDoorUseCase(
    private val progressRepository: ProgressRepository,
    private val doorAccess: DoorAccess,
    private val clock: AppClock,
) {
    suspend operator fun invoke(day: Int): OpenDoorResult {
        if (progressRepository.progress.first().day(day).isOpened) return OpenDoorResult.AlreadyOpen
        if (day !in doorAccess.unlockedDays.first()) return OpenDoorResult.Locked

        progressRepository.update { progress ->
            val current = progress.day(day)
            if (current.isOpened) progress else progress.with(day, current.copy(openedAt = clock.now()))
        }
        return OpenDoorResult.Opened
    }
}
