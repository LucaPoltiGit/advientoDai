package com.adviento.calendario.data.tree

import com.adviento.calendario.domain.repository.TreeRepository
import com.adviento.calendario.model.TreeState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest

/** Elige entre el arbolito real y el del Tester según [useTester]. */
class SwitchingTreeRepository(
    private val real: TreeRepository,
    private val tester: TreeRepository,
    private val useTester: Flow<Boolean>,
) : TreeRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val state: Flow<TreeState> = useTester.flatMapLatest { if (it) tester.state else real.state }

    override suspend fun update(transform: (TreeState) -> TreeState) =
        (if (useTester.first()) tester else real).update(transform)
}
