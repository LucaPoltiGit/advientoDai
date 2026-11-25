package com.adviento.calendario.domain.time

import com.adviento.calendario.domain.repository.TesterSettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class TesterDoorAccess(
    settingsRepository: TesterSettingsRepository,
    realAccess: DoorAccess,
    policy: UnlockPolicy,
) : DoorAccess {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val unlockedDays: Flow<Set<Int>> = settingsRepository.settings.flatMapLatest { settings ->
        val byDate = settings.simulatedDay
            ?.let { flowOf(policy.unlockedDays(policy.dateOf(it))) }
            ?: realAccess.unlockedDays
        byDate.map { it + settings.forcedDays }
    }.distinctUntilChanged()
}
