package com.adviento.calendario.ui.screens.game

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.game16.GameRules
import com.adviento.calendario.domain.game16.GameSound
import com.adviento.calendario.domain.game16.GameSounds
import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import com.adviento.calendario.domain.repository.GameProgressRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "GameMenuViewModel"

/**
 * Menú del juego del 16: los 9 niveles (cada uno se habilita con la puerta de su día), las monedas y
 * los accesos a la casa y a la máquina.
 */
class GameMenuViewModel(
    private val progress: GameProgressRepository,
    unlockedDays: Flow<Set<Int>>,
    private val forceUnlock: Boolean,
    private val sounds: GameSounds,
) : ViewModel() {

    /** Los niveles que se festejan como nuevos en esta visita (se guardan como vistos enseguida). */
    private val freshThisVisit = HashSet<Int>()

    val uiState: StateFlow<GameMenuUiState> = combine(progress.progress, unlockedDays) { game, days ->
        val unlocked = GameRules.unlockedLevels(days, forceUnlock)
        val fresh = GameRules.newLevels(game, unlocked)
        if (fresh.isNotEmpty()) markSeen(fresh)
        GameMenuUiState(
            loading = false,
            levels = PlatformerLevels.days.map { day ->
                val record = game.level(day)
                LevelEntry(day, day in unlocked, record.won, record.coins.size, fresh = day in freshThisVisit)
            },
            coins = game.coinsAvailable,
            furnitureWon = game.furniture.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GameMenuUiState())

    fun onTap() = sounds.play(GameSound.MenuTap)

    private fun markSeen(levels: List<Int>) {
        freshThisVisit += levels
        sounds.play(GameSound.LevelUnlocked)
        viewModelScope.launch {
            try {
                progress.update { GameRules.markSeen(it, levels) }
            } catch (e: IOException) {
                Log.w(TAG, "No se pudieron marcar los niveles nuevos", e)
            }
        }
    }
}
