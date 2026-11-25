package com.adviento.calendario.domain.repository

import com.adviento.calendario.model.AdventCalendar

interface ContentRepository {
    suspend fun load(): ContentResult
}

sealed interface ContentResult {
    data class Ready(val calendar: AdventCalendar) : ContentResult

    /** [reason] es un diagnóstico técnico, no un texto para mostrar tal cual a quien usa la app. */
    data class Invalid(val reason: String) : ContentResult
}
