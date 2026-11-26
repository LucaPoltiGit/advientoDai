package com.adviento.calendario.model

import kotlinx.serialization.Serializable

@Serializable
data class AppSettings(
    val soundEnabled: Boolean = true,
    /** Quien usa la app cerró la tarjeta que invita a activar los avisos. */
    val notificationPromptDismissed: Boolean = false,
    /** Ya se mostró el pedido de permiso del sistema; la próxima vez se abren los ajustes. */
    val notificationPermissionAsked: Boolean = false,
)
