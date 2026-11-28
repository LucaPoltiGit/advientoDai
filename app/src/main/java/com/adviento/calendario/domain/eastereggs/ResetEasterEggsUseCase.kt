package com.adviento.calendario.domain.eastereggs

import com.adviento.calendario.domain.repository.EasterEggRepository

/** Solo para el Modo Tester: vuelve a esconder todos los encontrados y a dormir al gatito uiiai. */
class ResetEasterEggsUseCase(private val repository: EasterEggRepository) {
    suspend operator fun invoke() {
        repository.update { it.copy(found = emptySet(), uiiaiActivated = false) }
    }
}
