package com.adviento.calendario.domain.time

import com.adviento.calendario.domain.repository.TesterSettingsRepository
import java.time.Duration
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class TesterDoorAccess(
    private val settingsRepository: TesterSettingsRepository,
    private val realAccess: DoorAccess,
    private val policy: UnlockPolicy,
) : DoorAccess {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val unlockedDays: Flow<Set<Int>> = settingsRepository.settings.flatMapLatest { settings ->
        val byDate = settings.simulatedDay
            ?.let { flowOf(policy.unlockedDays(policy.dateOf(it))) }
            ?: realAccess.unlockedDays
        byDate.map { it + settings.forcedDays }
    }.distinctUntilChanged()

    override suspend fun timeUntilUnlock(day: Int): Duration? {
        val settings = settingsRepository.settings.first()
        if (day in settings.forcedDays) return null
        val simulated = settings.simulatedDay ?: return realAccess.timeUntilUnlock(day)
        // Un día simulado arranca a las 00:00: la espera es una cantidad entera de días.
        return if (day > simulated) Duration.ofDays((day - simulated).toLong()) else null
    }
}
