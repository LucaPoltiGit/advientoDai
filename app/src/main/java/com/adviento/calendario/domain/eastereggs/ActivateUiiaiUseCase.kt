package com.adviento.calendario.domain.eastereggs

import com.adviento.calendario.domain.repository.EasterEggRepository

/** El primer toque al gatito uiiai lo deja bailando para siempre. */
class ActivateUiiaiUseCase(private val repository: EasterEggRepository) {
    suspend operator fun invoke() {
        repository.update { if (it.uiiaiActivated) it else it.copy(uiiaiActivated = true) }
    }
}
