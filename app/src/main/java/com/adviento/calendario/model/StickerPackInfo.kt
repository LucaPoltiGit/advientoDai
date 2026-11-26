package com.adviento.calendario.model

import kotlinx.serialization.Serializable

/** Datos del pack de WhatsApp que no dependen del día. */
@Serializable
data class StickerPackInfo(
    val name: String = "Calendario de Adviento",
    val publisher: String = "Calendario de Adviento",
    val trayIcon: String = "stickers/tray.png",
)
