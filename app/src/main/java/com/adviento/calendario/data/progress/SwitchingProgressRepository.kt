package com.adviento.calendario.data.progress

import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.model.AdventProgress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest

/** Elige entre el progreso real y el del Tester según [useTester]. */
class SwitchingProgressRepository(
    private val real: ProgressRepository,
    private val tester: ProgressRepository,
    private val useTester: Flow<Boolean>,
) : ProgressRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val progress: Flow<AdventProgress> =
        useTester.flatMapLatest { if (it) tester.progress else real.progress }

    override suspend fun update(transform: (AdventProgress) -> AdventProgress) = current().update(transform)

    override suspend fun reset() = current().reset()

    private suspend fun current() = if (useTester.first()) tester else real
}
