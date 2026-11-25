package com.adviento.calendario.domain.repository

import com.adviento.calendario.model.AdventProgress
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    val progress: Flow<AdventProgress>

    /** Aplica [transform] de forma atómica sobre el último estado guardado. */
    suspend fun update(transform: (AdventProgress) -> AdventProgress)

    suspend fun reset()
}
