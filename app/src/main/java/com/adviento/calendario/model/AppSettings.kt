package com.adviento.calendario.model

import java.time.LocalTime
import kotlinx.serialization.Serializable

@Serializable
data class AppSettings(
    val soundEnabled: Boolean = true,
    /** Quien usa la app cerró la tarjeta que invita a activar los avisos. */
    val notificationPromptDismissed: Boolean = false,
    /** Ya se mostró el pedido de permiso del sistema; la próxima vez se abren los ajustes. */
    val notificationPermissionAsked: Boolean = false,
    val notificationsEnabled: Boolean = true,
    /** Minuto del día del aviso: 0 es 00:00, 480 es 08:00. */
    val reminderMinuteOfDay: Int = 0,
    /** Colores elegidos; `null` mientras no se elija: se sigue el modo del celular. */
    val theme: AppTheme? = null,
) {
    val reminderTime: LocalTime
        get() = reminderMinuteOfDay.coerceIn(0, MINUTES_PER_DAY - 1).let { LocalTime.of(it / 60, it % 60) }
}

private const val MINUTES_PER_DAY = 24 * 60
