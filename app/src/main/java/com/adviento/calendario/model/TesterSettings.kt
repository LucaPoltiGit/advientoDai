package com.adviento.calendario.model

import kotlinx.serialization.Serializable

/**
 * Con [simulatedDay] nulo, el Tester usa la fecha real.
 * Con [useInApp], la pantalla del calendario muestra los datos del Tester en vez de los reales.
 */
@Serializable
data class TesterSettings(
    val simulatedDay: Int? = null,
    val forcedDays: Set<Int> = emptySet(),
    val useInApp: Boolean = false,
)
