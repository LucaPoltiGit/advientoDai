package com.adviento.calendario.ui.screens.platformer

import androidx.lifecycle.ViewModel
import com.adviento.calendario.domain.game16.GameSounds
import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.domain.platformer.PlatformerSoundCues
import com.adviento.calendario.domain.platformer.PlatformerInput
import com.adviento.calendario.domain.platformer.PlatformerWorld
import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Juego del 16 (versión de prueba): elegir nivel y personaje, y jugar. */
class PlatformerViewModel(private val sounds: GameSounds = GameSounds.Silent) : ViewModel() {
    private val _uiState = MutableStateFlow<PlatformerUiState>(PlatformerUiState.Picking(PlatformerLevels.FIRST_DAY))
    val uiState: StateFlow<PlatformerUiState> = _uiState.asStateFlow()

    private var world: PlatformerWorld? = null
    private var input = PlatformerInput()

    /** [day] `null` es el nivel de prueba. */
    fun onLevelSelected(day: Int?) {
        if (_uiState.value is PlatformerUiState.Picking) _uiState.value = PlatformerUiState.Picking(day)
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
        _uiState.value = PlatformerUiState.Picking(day)
    }

    /** Avanza el mundo; la pantalla lo llama en cada cuadro. */
    fun onFrame(seconds: Float) {
        val current = world ?: return
        val playing = _uiState.value as? PlatformerUiState.Playing ?: return
        current.update(seconds, input)
        val next = current.snapshot()
        PlatformerSoundCues.between(playing.snapshot, next).forEach(sounds::play)
        _uiState.value = playing.copy(snapshot = next)
    }

    fun onLeft(pressed: Boolean) { input = input.copy(left = pressed) }
    fun onRight(pressed: Boolean) { input = input.copy(right = pressed) }
    fun onJump(pressed: Boolean) { input = input.copy(jump = pressed) }
    fun onAttack(pressed: Boolean) { input = input.copy(attack = pressed) }

    private fun start(character: PlatformerCharacter, day: Int?) {
        val level = PlatformerLevels.build(day)
        val newWorld = PlatformerWorld(level, character)
        world = newWorld
        input = PlatformerInput()
        _uiState.value = PlatformerUiState.Playing(character, day, level, newWorld.snapshot())
    }
}
