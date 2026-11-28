package com.adviento.calendario.domain.eastereggs

import com.adviento.calendario.domain.repository.EasterEggRepository
import com.adviento.calendario.model.EasterEggId
import java.io.IOException
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** El easter egg de esta apertura de la app. */
class EasterEggSession(
    private val scope: CoroutineScope,
    private val repository: EasterEggRepository,
    private val random: Random,
) {
    private val currentEgg = MutableStateFlow<SessionEgg?>(null)
    val current: StateFlow<SessionEgg?> = currentEgg

    fun startNewSession() {
        scope.launch {
            val previous = try {
                repository.state.first().lastShown
            } catch (_: IOException) {
                null
            }
            val egg = EasterEggPicker.pick(previous, random)
            currentEgg.value = SessionEgg(egg)
            try {
                repository.update { it.copy(lastShown = egg) }
            } catch (_: IOException) {
                // Sin poder guardarlo, la próxima apertura quizás lo repita: no vale la pena cortar nada.
            }
        }
    }

    /** Solo para el Modo Tester. */
    fun force(egg: EasterEggId) {
        currentEgg.update { SessionEgg(egg, forcedTimes = (it?.forcedTimes ?: 0) + 1) }
    }
}
