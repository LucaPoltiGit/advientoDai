package com.adviento.calendario.stickers

import com.adviento.calendario.model.AdventCalendar
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.model.StickerPackInfo
import com.adviento.calendario.model.Sticker
import com.adviento.calendario.testDay
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StickerPackCatalogTest {
    private val info = StickerPackInfo(name = "Adviento", publisher = "Con cariño", trayIcon = "stickers/tray.png")

    /** Cada día trae [perDay] stickers. */
    private fun calendar(perDay: Int) = AdventCalendar(
        (1..24).map { day -> testDay(day, stickers = List(perDay) { Sticker("stickers/d${day}_$it.webp", "S$day-$it") }) },
        info,
    )

    private fun revealed(vararg days: Int) = days.fold(AdventProgress()) { progress, day ->
        progress.with(day, DayProgress(openedAt = Instant.EPOCH, codeValidatedAt = Instant.EPOCH))
    }

    @Test
    fun `sin dias revelados no hay packs`() =
        assertEquals(emptyList<StickerPackDefinition>(), buildStickerPacks(calendar(1), AdventProgress()))

    @Test
    fun `solo suma stickers revelados, en orden de dia`() {
        val packs = buildStickerPacks(calendar(1), revealed(5, 2, 9))
        assertEquals(1, packs.size)
        assertEquals(listOf("S2-0", "S5-0", "S9-0"), packs.single().stickers.map { it.description })
        assertEquals(0, packs.single().missingForMinimum)
    }

    @Test
    fun `una puerta abierta sin codigo no suma stickers`() {
        val progress = AdventProgress().with(3, DayProgress(openedAt = Instant.EPOCH))
        assertEquals(emptyList<StickerPackDefinition>(), buildStickerPacks(calendar(1), progress))
    }

    @Test
    fun `avisa cuantos faltan para el minimo`() =
        assertEquals(1, buildStickerPacks(calendar(1), revealed(1, 2)).single().missingForMinimum)

    @Test
    fun `parte en packs de hasta 30 con identificadores estables`() {
        val packs = buildStickerPacks(calendar(2), revealed(*(1..16).toList().toIntArray()))
        assertEquals(listOf(30, 2), packs.map { it.stickers.size })
        assertEquals(listOf("adviento_1", "adviento_2"), packs.map { it.id })
        assertEquals(listOf("Adviento 1", "Adviento 2"), packs.map { it.name })
        assertEquals(1, packs[1].missingForMinimum)
        assertTrue(packs.all { it.trayIcon == "stickers/tray.png" && it.publisher == "Con cariño" })
    }

    @Test
    fun `con un solo pack el nombre va sin numero`() =
        assertEquals("Adviento", buildStickerPacks(calendar(1), revealed(1, 2, 3)).single().name)

    @Test
    fun `el nombre de archivo sale de la ruta del asset`() =
        assertEquals("d1_0.webp", buildStickerPacks(calendar(1), revealed(1)).single().stickers.single().fileName)
}
