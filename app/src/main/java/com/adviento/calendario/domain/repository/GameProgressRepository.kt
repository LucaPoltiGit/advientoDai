package com.adviento.calendario.domain.repository

import com.adviento.calendario.model.game16.GameProgress
import kotlinx.coroutines.flow.Flow

interface GameProgressRepository {
    val progress: Flow<GameProgress>

    /** Aplica [transform] de forma atómica sobre el último progreso guardado. */
    suspend fun update(transform: (GameProgress) -> GameProgress)
}
