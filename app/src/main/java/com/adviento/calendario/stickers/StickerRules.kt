package com.adviento.calendario.stickers

import com.adviento.calendario.core.constants.EMOJIS_PER_STICKER_MAX
import com.adviento.calendario.core.constants.STICKER_MAX_BYTES
import com.adviento.calendario.core.constants.STICKER_SIZE_PX
import com.adviento.calendario.core.constants.TRAY_ICON_MAX_BYTES
import com.adviento.calendario.core.constants.TRAY_ICON_SIZE_PX

/** Lo que se sabe de un archivo de imagen sin cargarlo entero. */
data class StickerFileInfo(
    val path: String,
    val exists: Boolean,
    val width: Int,
    val height: Int,
    val bytes: Long,
    val mimeType: String?,
)

sealed interface StickerProblem {
    val path: String

    data class Missing(override val path: String) : StickerProblem
    data class WrongFormat(override val path: String, val expected: String) : StickerProblem
    data class WrongSize(override val path: String, val width: Int, val height: Int, val expected: Int) : StickerProblem
    data class TooHeavy(override val path: String, val bytes: Long, val maxBytes: Long) : StickerProblem
    data class WrongEmojiCount(override val path: String, val count: Int) : StickerProblem
}

/** Requisitos de WhatsApp para stickers estáticos y el ícono del pack. */
object WhatsAppStickerRules {
    fun checkSticker(info: StickerFileInfo, emojis: Int): List<StickerProblem> =
        checkImage(info, "image/webp", "WebP", STICKER_SIZE_PX, STICKER_MAX_BYTES) +
            listOfNotNull(
                StickerProblem.WrongEmojiCount(info.path, emojis).takeIf { emojis !in 1..EMOJIS_PER_STICKER_MAX },
            )

    fun checkTrayIcon(info: StickerFileInfo): List<StickerProblem> =
        checkImage(info, "image/png", "PNG", TRAY_ICON_SIZE_PX, TRAY_ICON_MAX_BYTES)

    private fun checkImage(
        info: StickerFileInfo,
        mimeType: String,
        formatName: String,
        sizePx: Int,
        maxBytes: Long,
    ): List<StickerProblem> {
        if (!info.exists) return listOf(StickerProblem.Missing(info.path))
        return listOfNotNull(
            StickerProblem.WrongFormat(info.path, formatName).takeIf { info.mimeType != mimeType },
            StickerProblem.WrongSize(info.path, info.width, info.height, sizePx)
                .takeIf { info.width != sizePx || info.height != sizePx },
            StickerProblem.TooHeavy(info.path, info.bytes, maxBytes).takeIf { info.bytes > maxBytes },
        )
    }
}

/** Lee tamaño, peso y formato de un archivo del pack. */
fun interface StickerInspector {
    suspend fun inspect(path: String): StickerFileInfo
}
