package com.adviento.calendario.data.tree

import androidx.datastore.core.DataStore
import com.adviento.calendario.domain.repository.TreeRepository
import com.adviento.calendario.model.TreeState
import kotlinx.coroutines.flow.Flow

class DataStoreTreeRepository internal constructor(
    private val dataStore: DataStore<TreeState>,
) : TreeRepository {

    override val state: Flow<TreeState> = dataStore.data

    override suspend fun update(transform: (TreeState) -> TreeState) {
        dataStore.updateData { transform(it) }
    }
}
