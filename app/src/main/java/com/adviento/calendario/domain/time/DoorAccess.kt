package com.adviento.calendario.domain.time

import java.time.Duration
import kotlinx.coroutines.flow.Flow

interface DoorAccess {
    /** Días habilitados; vuelve a emitir cuando cambian. */
    val unlockedDays: Flow<Set<Int>>

    /** Cuánto falta para que se habilite [day], o `null` si ya está habilitado. */
    suspend fun timeUntilUnlock(day: Int): Duration?
}
