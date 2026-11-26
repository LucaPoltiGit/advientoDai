package com.adviento.calendario.domain.time

import java.time.Instant

/** Próxima puerta que se habilita y en qué instante. */
data class UpcomingUnlock(val day: Int, val at: Instant)
