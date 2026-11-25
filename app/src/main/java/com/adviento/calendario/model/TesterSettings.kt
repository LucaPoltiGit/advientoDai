package com.adviento.calendario.model

import kotlinx.serialization.Serializable

/** Con [simulatedDay] nulo, el Tester usa la fecha real. */
@Serializable
data class TesterSettings(
    val simulatedDay: Int? = null,
    val forcedDays: Set<Int> = emptySet(),
)
