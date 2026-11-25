package com.adviento.calendario.data.progress

import androidx.datastore.core.DataStore
import com.adviento.calendario.domain.repository.TesterSettingsRepository
import com.adviento.calendario.model.TesterSettings
import kotlinx.coroutines.flow.Flow

class DataStoreTesterSettingsRepository internal constructor(
    private val dataStore: DataStore<TesterSettings>,
) : TesterSettingsRepository {

    override val settings: Flow<TesterSettings> = dataStore.data

    override suspend fun update(transform: (TesterSettings) -> TesterSettings) {
        dataStore.updateData { transform(it) }
    }
}
