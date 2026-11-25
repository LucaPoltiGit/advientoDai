package com.adviento.calendario.domain.repository

import com.adviento.calendario.model.TesterSettings
import kotlinx.coroutines.flow.Flow

interface TesterSettingsRepository {
    val settings: Flow<TesterSettings>

    suspend fun update(transform: (TesterSettings) -> TesterSettings)
}
