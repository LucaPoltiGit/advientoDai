package com.adviento.calendario.domain.time

import java.time.Duration
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest

/** Elige entre el acceso real y el del Tester según [useTester]. */
class SwitchingDoorAccess(
    private val real: DoorAccess,
    private val tester: DoorAccess,
    private val useTester: Flow<Boolean>,
) : DoorAccess {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val unlockedDays: Flow<Set<Int>> =
        useTester.flatMapLatest { if (it) tester.unlockedDays else real.unlockedDays }

    override suspend fun timeUntilUnlock(day: Int): Duration? =
        (if (useTester.first()) tester else real).timeUntilUnlock(day)
}
