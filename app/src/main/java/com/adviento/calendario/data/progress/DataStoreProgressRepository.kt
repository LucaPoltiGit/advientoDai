package com.adviento.calendario.data.progress

import androidx.datastore.core.DataStore
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.model.AdventProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreProgressRepository internal constructor(
    private val dataStore: DataStore<ProgressDto>,
) : ProgressRepository {

    override val progress: Flow<AdventProgress> = dataStore.data.map { it.toModel() }

    override suspend fun update(transform: (AdventProgress) -> AdventProgress) {
        dataStore.updateData { transform(it.toModel()).toDto() }
    }

    override suspend fun reset() {
        dataStore.updateData { ProgressDto() }
    }
}
