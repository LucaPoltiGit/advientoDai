package com.adviento.calendario.ui.screens.machine

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.game16.GameRules
import com.adviento.calendario.domain.game16.GameSound
import com.adviento.calendario.domain.game16.GameSounds
import com.adviento.calendario.domain.game16.PachinkoBoard
import com.adviento.calendario.domain.game16.PachinkoDrop
import com.adviento.calendario.domain.repository.GameProgressRepository
import com.adviento.calendario.model.game16.GameProgress
import com.adviento.calendario.model.house.FurnitureKind
import java.io.IOException
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "MachineViewModel"

/** Velocidad del lanzador (radianes por segundo) y mínimo entre dos sonidos de clavito. */
private const val LAUNCHER_SPEED = 1.7f
private const val PEG_SOUND_GAP = 0.07f

/**
 * Máquina de monedas: un lanzador va y viene arriba; al tirar, la moneda cae entre los clavitos y el
 * mueble del casillero donde termina se gana (se gasta la moneda).
 */
class MachineViewModel(
    private val progress: GameProgressRepository,
    unlockedDays: Flow<Set<Int>>,
    private val forceUnlock: Boolean,
    private val sounds: GameSounds,
    private val random: Random = Random.Default,
) : ViewModel() {

    val board = PachinkoBoard()

    private val _uiState = MutableStateFlow(MachineUiState())
    val uiState: StateFlow<MachineUiState> = _uiState.asStateFlow()

    private var latest = GameProgress()
    private var pool: List<FurnitureKind> = emptyList()
    private var drop: PachinkoDrop? = null
    private var time = 0f
    private var lastPegSound = 0f

    init {
        viewModelScope.launch {
            combine(progress.progress, unlockedDays) { game, days -> game to GameRules.unlockedLevels(days, forceUnlock) }
                .collect { (game, levels) ->
                    latest = game
                    val newPool = GameRules.prizePool(game, levels)
                    val state = _uiState.value
                    // Los casilleros se sortean de nuevo solo entre tiros (no mientras cae o se festeja).
                    val slots = if (state.loading || (state.phase == MachinePhase.Ready && newPool != pool)) {
                        GameRules.slotPrizes(newPool, board.slots, random)
                    } else {
                        state.slots
                    }
                    pool = newPool
                    _uiState.update { it.copy(loading = false, coins = game.coinsAvailable, slots = slots) }
                }
        }
    }

    fun onFrame(seconds: Float) {
        time += seconds
        val launcher = board.width / 2 + (board.width / 2 - PachinkoDrop.RADIUS) * sin(time * LAUNCHER_SPEED)
        val current = drop
        if (current == null) {
            _uiState.update { it.copy(launcherX = launcher) }
            return
        }
        if (current.update(seconds) > 0 && time - lastPegSound > PEG_SOUND_GAP) {
            sounds.play(GameSound.Peg)
            lastPegSound = time
        }
        val ball = current.ball
        _uiState.update { it.copy(ball = ball, launcherX = launcher) }
        val slot = ball.landedSlot ?: return
        drop = null
        val kind = _uiState.value.slots.getOrNull(slot) ?: return
        sounds.play(GameSound.SlotHit)
        viewModelScope.launch {
            var saved = false
            try {
                progress.update { game -> GameRules.spendCoin(game, kind)?.also { saved = true } ?: game }
            } catch (e: IOException) {
                Log.w(TAG, "No se pudo guardar el mueble ganado", e)
            }
            if (saved) {
                sounds.play(GameSound.FurnitureWon)
                _uiState.update { it.copy(phase = MachinePhase.Won(kind)) }
            } else {
                onAgain()
            }
        }
    }

    fun onDrop() {
        val state = _uiState.value
        if (!state.canDrop) return
        sounds.play(GameSound.CoinInsert)
        drop = PachinkoDrop(board, state.launcherX, random)
        _uiState.update { it.copy(phase = MachinePhase.Dropping, ball = drop?.ball) }
    }

    /** Después de ganar: casilleros nuevos y otra vez a tirar. */
    fun onAgain() {
        _uiState.update {
            it.copy(phase = MachinePhase.Ready, ball = null, slots = GameRules.slotPrizes(pool, board.slots, random))
        }
    }
}
