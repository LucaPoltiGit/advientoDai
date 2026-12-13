package com.adviento.calendario.data.house

import androidx.datastore.core.DataStore
import com.adviento.calendario.domain.repository.HouseRepository
import com.adviento.calendario.model.house.HouseState
import kotlinx.coroutines.flow.Flow

class DataStoreHouseRepository internal constructor(
    private val dataStore: DataStore<HouseState>,
) : HouseRepository {

    override val state: Flow<HouseState> = dataStore.data

    override suspend fun update(transform: (HouseState) -> HouseState) {
        dataStore.updateData { transform(it) }
    }
}
