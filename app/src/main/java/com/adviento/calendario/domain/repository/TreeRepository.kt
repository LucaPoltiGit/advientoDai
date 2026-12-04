package com.adviento.calendario.domain.repository

import com.adviento.calendario.model.TreeState
import kotlinx.coroutines.flow.Flow

interface TreeRepository {
    val state: Flow<TreeState>

    /** Aplica [transform] de forma atómica sobre el último estado guardado. */
    suspend fun update(transform: (TreeState) -> TreeState)
}
