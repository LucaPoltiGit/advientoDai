package com.adviento.calendario.domain.repository

import com.adviento.calendario.model.EasterEggState
import kotlinx.coroutines.flow.Flow

interface EasterEggRepository {
    val state: Flow<EasterEggState>

    suspend fun update(transform: (EasterEggState) -> EasterEggState)
}
