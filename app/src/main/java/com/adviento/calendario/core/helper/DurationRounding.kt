package com.adviento.calendario.core.helper

import java.time.Duration

/** Minutos enteros redondeados hacia arriba: con 30 s de espera se muestra "1 min", nunca "0 min". */
fun Duration.ceilMinutes(): Long = (toMillis() + MILLIS_PER_MINUTE - 1) / MILLIS_PER_MINUTE

private const val MILLIS_PER_MINUTE = 60_000L
