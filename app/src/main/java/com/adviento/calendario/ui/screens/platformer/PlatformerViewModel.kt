package com.adviento.calendario.ui.screens.platformer

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.game16.GameRules
import com.adviento.calendario.domain.platformer.PlatformerSnapshot
import com.adviento.calendario.domain.repository.GameProgressRepository
import java.io.IOException
import kotlinx.coroutines.launch
import com.adviento.calendario.domain.game16.GameSounds
import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.domain.platformer.PlatformerSoundCues
import com.adviento.calendario.domain.platformer.PlatformerInput
import com.adviento.calendario.domain.platformer.PlatformerWorld
import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.adviento.calendario.model.house.FurnitureKind

private const val TAG = "PlatformerViewModel"

/**
 * Juego del 16: elegir personaje (y nivel, desde el Tester) y jugar. Al llegar a la meta de un nivel de
 * verdad, sus monedas se guardan en [progress].
 *
 * [startDay]: el nivel que se eligió en el menú; `null` abre el elegidor de niveles del Tester.
 */
class PlatformerViewModel(
    private val sounds: GameSounds = GameSounds.Silent,
    private val progress: GameProgressRepository? = null,
    startDay: Int? = null,
) : ViewModel() {
    private val chooseLevel = startDay == null
    private val _uiState = MutableStateFlow<PlatformerUiState>(
        PlatformerUiState.Picking(startDay ?: PlatformerLevels.FIRST_DAY, chooseLevel),
    )
    val uiState: StateFlow<PlatformerUiState> = _uiState.asStateFlow()

    private var world: PlatformerWorld? = null
    private var input = PlatformerInput()

    /** [day] `null` es el nivel de prueba. */
    fun onLevelSelected(day: Int?) {
        if (_uiState.value is PlatformerUiState.Picking && chooseLevel) _uiState.value = PlatformerUiState.Picking(day, chooseLevel)
    }

    fun onCharacterPicked(character: PlatformerCharacter) {
        val picking = _uiState.value as? PlatformerUiState.Picking ?: return
        start(character, picking.day)
    }

    fun onRestart() {
        val playing = _uiState.value as? PlatformerUiState.Playing ?: return
        start(playing.character, playing.day)
    }

    fun onChangeCharacter() {
        val day = (_uiState.value as? PlatformerUiState.Playing)?.day ?: PlatformerLevels.FIRST_DAY
        world = null
        input = PlatformerInput()
        sounds.loop(null)
        _uiState.value = PlatformerUiState.Picking(day, chooseLevel)
    }

    /** Avanza el mundo; la pantalla lo llama en cada cuadro. */
    fun onFrame(seconds: Float) {
        val current = world ?: return
        val playing = _uiState.value as? PlatformerUiState.Playing ?: return
        current.update(seconds, input)
        val next = current.snapshot()
        PlatformerSoundCues.between(playing.snapshot, next).forEach(sounds::play)
        sounds.loop(PlatformerSoundCues.steps(next, playing.level.scene))
        if (playing.snapshot.wonTime == null && next.wonTime != null) saveWin(playing.day, next)
        _uiState.update { if (it is PlatformerUiState.Playing) it.copy(snapshot = next) else it }
    }

    fun onLeft(pressed: Boolean) { input = input.copy(left = pressed) }
    fun onRight(pressed: Boolean) { input = input.copy(right = pressed) }
    fun onJump(pressed: Boolean) { input = input.copy(jump = pressed) }
    fun onAttack(pressed: Boolean) { input = input.copy(attack = pressed) }

    private fun saveWin(day: Int?, snapshot: PlatformerSnapshot) {
        val repository = progress ?: return
        if (day == null) return
        val coins = snapshot.coins.withIndex().filter { it.value.collectedAt != null }.mapTo(HashSet()) { it.index }
        viewModelScope.launch {
            try {
                var decor = emptyList<FurnitureKind>()
                repository.update { before ->
                    GameRules.recordWin(before, day, coins).also { after ->
                        decor = if (before.level(day).decor.isEmpty()) after.level(day).decor else emptyList()
                    }
                }
                _uiState.update { state ->
                    val sameWin = state is PlatformerUiState.Playing && state.day == day && state.snapshot.wonTime != null
                    if (sameWin) (state as PlatformerUiState.Playing).copy(decorWon = decor) else state
                }
            } catch (e: IOException) {
                Log.w(TAG, "No se pudo guardar el nivel $day", e)
            }
        }
    }

    private fun start(character: PlatformerCharacter, day: Int?) {
        val level = PlatformerLevels.build(day)
        val newWorld = PlatformerWorld(level, character)
        world = newWorld
        input = PlatformerInput()
        _uiState.value = PlatformerUiState.Playing(character, day, level, newWorld.snapshot())
    }
}
