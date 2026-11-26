package com.adviento.calendario.stickers

import org.junit.Assert.assertEquals
import org.junit.Test

class WhatsAppStickerRulesTest {
    private fun sticker(
        width: Int = 512,
        height: Int = 512,
        bytes: Long = 80_000,
        mime: String? = "image/webp",
        exists: Boolean = true,
    ) = StickerFileInfo("stickers/a.webp", exists, width, height, bytes, mime)

    @Test
    fun `un sticker correcto no tiene problemas`() =
        assertEquals(emptyList<StickerProblem>(), WhatsAppStickerRules.checkSticker(sticker(), emojis = 1))

    @Test
    fun `avisa si falta el archivo y no sigue revisando`() = assertEquals(
        listOf(StickerProblem.Missing("stickers/a.webp")),
        WhatsAppStickerRules.checkSticker(sticker(exists = false), emojis = 1),
    )

    @Test
    fun `exige webp de 512 por 512 y menos de 100 KB`() = assertEquals(
        listOf(
            StickerProblem.WrongFormat("stickers/a.webp", expected = "WebP"),
            StickerProblem.WrongSize("stickers/a.webp", 500, 512, expected = 512),
            StickerProblem.TooHeavy("stickers/a.webp", 102_401, maxBytes = 102_400),
        ),
        WhatsAppStickerRules.checkSticker(sticker(width = 500, bytes = 102_401, mime = "image/png"), emojis = 1),
    )

    @Test
    fun `acepta justo 100 KB`() =
        assertEquals(emptyList<StickerProblem>(), WhatsAppStickerRules.checkSticker(sticker(bytes = 102_400), 1))

    @Test
    fun `pide entre uno y tres emojis`() {
        assertEquals(
            listOf(StickerProblem.WrongEmojiCount("stickers/a.webp", 0)),
            WhatsAppStickerRules.checkSticker(sticker(), emojis = 0),
        )
        assertEquals(
            listOf(StickerProblem.WrongEmojiCount("stickers/a.webp", 4)),
            WhatsAppStickerRules.checkSticker(sticker(), emojis = 4),
        )
    }

    @Test
    fun `el icono es png de 96 por 96 y menos de 50 KB`() {
        val ok = StickerFileInfo("stickers/tray.png", true, 96, 96, 51_200, "image/png")
        assertEquals(emptyList<StickerProblem>(), WhatsAppStickerRules.checkTrayIcon(ok))
        assertEquals(
            listOf(
                StickerProblem.WrongSize("stickers/tray.png", 512, 512, expected = 96),
                StickerProblem.TooHeavy("stickers/tray.png", 60_000, maxBytes = 51_200),
            ),
            WhatsAppStickerRules.checkTrayIcon(ok.copy(width = 512, height = 512, bytes = 60_000)),
        )
    }
}
