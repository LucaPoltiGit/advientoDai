package com.adviento.calendario.domain.time

import kotlinx.coroutines.flow.Flow

interface DoorAccess {
    /** Días habilitados; vuelve a emitir cuando cambian. */
    val unlockedDays: Flow<Set<Int>>
}
