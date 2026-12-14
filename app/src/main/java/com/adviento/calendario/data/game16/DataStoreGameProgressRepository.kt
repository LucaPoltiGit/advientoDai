package com.adviento.calendario.data.game16

import androidx.datastore.core.DataStore
import com.adviento.calendario.domain.repository.GameProgressRepository
import com.adviento.calendario.model.game16.GameProgress
import kotlinx.coroutines.flow.Flow

class DataStoreGameProgressRepository internal constructor(
    private val dataStore: DataStore<GameProgress>,
) : GameProgressRepository {

    override val progress: Flow<GameProgress> = dataStore.data

    override suspend fun update(transform: (GameProgress) -> GameProgress) {
        dataStore.updateData { transform(it) }
    }
}
