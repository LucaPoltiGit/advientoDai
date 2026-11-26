package com.adviento.calendario.data.eastereggs

import androidx.datastore.core.DataStore
import com.adviento.calendario.domain.repository.EasterEggRepository
import com.adviento.calendario.model.EasterEggState
import kotlinx.coroutines.flow.Flow

class DataStoreEasterEggRepository internal constructor(
    private val dataStore: DataStore<EasterEggState>,
) : EasterEggRepository {

    override val state: Flow<EasterEggState> = dataStore.data

    override suspend fun update(transform: (EasterEggState) -> EasterEggState) {
        dataStore.updateData { transform(it) }
    }
}
