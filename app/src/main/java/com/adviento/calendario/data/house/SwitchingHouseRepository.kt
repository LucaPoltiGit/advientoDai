package com.adviento.calendario.data.house

import com.adviento.calendario.domain.repository.HouseRepository
import com.adviento.calendario.model.house.HouseState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest

/** Elige entre la casa real y la del Tester según [useTester]. */
class SwitchingHouseRepository(
    private val real: HouseRepository,
    private val tester: HouseRepository,
    private val useTester: Flow<Boolean>,
) : HouseRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val state: Flow<HouseState> = useTester.flatMapLatest { if (it) tester.state else real.state }

    override suspend fun update(transform: (HouseState) -> HouseState) =
        (if (useTester.first()) tester else real).update(transform)
}
