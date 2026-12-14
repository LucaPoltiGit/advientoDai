package com.adviento.calendario.data.game16

import com.adviento.calendario.domain.repository.GameProgressRepository
import com.adviento.calendario.model.game16.GameProgress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest

/** Elige entre el progreso real del juego y el del Tester según [useTester]. */
class SwitchingGameProgressRepository(
    private val real: GameProgressRepository,
    private val tester: GameProgressRepository,
    private val useTester: Flow<Boolean>,
) : GameProgressRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val progress: Flow<GameProgress> = useTester.flatMapLatest { if (it) tester.progress else real.progress }

    override suspend fun update(transform: (GameProgress) -> GameProgress) =
        (if (useTester.first()) tester else real).update(transform)
}
