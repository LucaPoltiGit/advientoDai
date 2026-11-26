package com.adviento.calendario.domain.eastereggs

import com.adviento.calendario.domain.repository.EasterEggRepository
import com.adviento.calendario.model.EasterEggId

class MarkEasterEggFoundUseCase(private val repository: EasterEggRepository) {
    suspend operator fun invoke(egg: EasterEggId) {
        repository.update { if (egg in it.found) it else it.copy(found = it.found + egg) }
    }
}
