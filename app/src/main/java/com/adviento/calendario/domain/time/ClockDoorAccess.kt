package com.adviento.calendario.domain.time

import java.time.Duration
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

class ClockDoorAccess(
    private val clock: AppClock,
    private val policy: UnlockPolicy,
) : DoorAccess {

    override val unlockedDays: Flow<Set<Int>> = flow {
        while (true) {
            emit(policy.unlockedDays(clock.today()))
            delay(millisUntilNextCheck())
        }
    }.distinctUntilChanged()

    override suspend fun timeUntilUnlock(day: Int): Duration? {
        val unlockAt = policy.dateOf(day).atStartOfDay(clock.zone()).toInstant()
        return Duration.between(clock.now(), unlockAt).takeIf { !it.isNegative && !it.isZero }
    }

    /** Apunta a la medianoche, con un tope para notar cambios manuales de hora o de zona. */
    private fun millisUntilNextCheck(): Long {
        val midnight = clock.today().plusDays(1).atStartOfDay(clock.zone()).toInstant()
        return Duration.between(clock.now(), midnight).toMillis().coerceIn(1, MAX_WAIT_MILLIS)
    }

    private companion object {
        const val MAX_WAIT_MILLIS = 30_000L
    }
}
