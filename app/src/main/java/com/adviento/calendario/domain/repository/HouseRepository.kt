package com.adviento.calendario.domain.repository

import com.adviento.calendario.model.house.HouseState
import kotlinx.coroutines.flow.Flow

interface HouseRepository {
    val state: Flow<HouseState>

    /** Aplica [transform] de forma atómica sobre el último estado guardado. */
    suspend fun update(transform: (HouseState) -> HouseState)
}
