package com.adviento.calendario.data.settings

import androidx.datastore.core.DataStore
import com.adviento.calendario.domain.repository.AppSettingsRepository
import com.adviento.calendario.model.AppSettings
import kotlinx.coroutines.flow.Flow

class DataStoreAppSettingsRepository internal constructor(
    private val dataStore: DataStore<AppSettings>,
) : AppSettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        dataStore.updateData { transform(it) }
    }
}
