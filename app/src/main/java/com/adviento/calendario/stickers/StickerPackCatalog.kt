package com.adviento.calendario.stickers

import com.adviento.calendario.core.constants.STICKERS_PER_PACK_MAX
import com.adviento.calendario.core.constants.STICKERS_PER_PACK_MIN
import com.adviento.calendario.model.AdventCalendar
import com.adviento.calendario.model.AdventProgress

data class PackSticker(val day: Int, val asset: String, val description: String, val emojis: List<String>) {
    val fileName: String get() = asset.substringAfterLast('/')
}

data class StickerPackDefinition(
    val id: String,
    val name: String,
    val publisher: String,
    val trayIcon: String,
    val stickers: List<PackSticker>,
) {
    val missingForMinimum: Int get() = (STICKERS_PER_PACK_MIN - stickers.size).coerceAtLeast(0)

    /** Cambia cuando cambia el contenido, para que WhatsApp vuelva a leer el pack. */
    val imageDataVersion: String get() = stickers.size.toString()

    val trayFileName: String get() = trayIcon.substringAfterLast('/')
}

/**
 * Packs acumulativos: los stickers de los días revelados, en orden de día,
 * repartidos en packs de hasta 30. Los identificadores no cambian al sumar stickers.
 */
fun buildStickerPacks(calendar: AdventCalendar, progress: AdventProgress): List<StickerPackDefinition> {
    val stickers = calendar.days
        .sortedBy { it.day }
        .filter { progress.day(it.day).isRevealed }
        .flatMap { day -> day.stickers.map { PackSticker(day.day, it.asset, it.description, it.emojis) } }
    val chunks = stickers.chunked(STICKERS_PER_PACK_MAX)
    val info = calendar.stickerPack
    return chunks.mapIndexed { index, chunk ->
        StickerPackDefinition(
            id = "adviento_${index + 1}",
            name = if (chunks.size == 1) info.name else "${info.name} ${index + 1}",
            publisher = info.publisher,
            trayIcon = info.trayIcon,
            stickers = chunk,
        )
    }
}
