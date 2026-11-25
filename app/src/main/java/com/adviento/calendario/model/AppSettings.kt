package com.adviento.calendario.model

import kotlinx.serialization.Serializable

@Serializable
data class AppSettings(val soundEnabled: Boolean = true)
