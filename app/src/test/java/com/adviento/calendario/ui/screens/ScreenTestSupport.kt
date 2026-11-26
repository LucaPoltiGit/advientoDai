package com.adviento.calendario.ui.screens

import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import java.time.Instant

fun progressOf(opened: List<Int> = emptyList(), revealed: List<Int> = emptyList()): AdventProgress {
    val withOpened = opened.fold(AdventProgress()) { p, d -> p.with(d, DayProgress(openedAt = Instant.EPOCH)) }
    return revealed.fold(withOpened) { p, d ->
        p.with(d, DayProgress(openedAt = Instant.EPOCH, codeValidatedAt = Instant.EPOCH))
    }
}
