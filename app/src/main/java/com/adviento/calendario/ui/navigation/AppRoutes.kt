package com.adviento.calendario.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object CalendarRoute

@Serializable
data class DayRoute(val day: Int)

@Serializable
data object TesterRoute
