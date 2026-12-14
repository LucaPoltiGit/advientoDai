package com.adviento.calendario.domain.game16

import com.adviento.calendario.model.game16.GameProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRulesTest {

    @Test
    fun `cada nivel se habilita con la puerta de su dia`() {
        assertEquals(emptyList<Int>(), GameRules.unlockedLevels((1..15).toSet(), forceUnlock = false))
        assertEquals(listOf(16, 17), GameRules.unlockedLevels((1..17).toSet(), forceUnlock = false))
        assertEquals((16..24).toList(), GameRules.unlockedLevels(emptySet(), forceUnlock = true))
        assertFalse(GameRules.isGameVisible((1..15).toSet(), forceUnlock = false))
        assertTrue(GameRules.isGameVisible((1..16).toSet(), forceUnlock = false))
    }

    @Test
    fun `volver a ganar solo suma las monedas que faltaban`() {
        var progress = GameRules.recordWin(GameProgress(), 16, setOf(0, 2))
        assertEquals(2, progress.coinsAvailable)
        progress = GameRules.recordWin(progress, 16, setOf(0, 1))
        assertEquals(3, progress.coinsAvailable)
        assertTrue(progress.level(16).won)
        // Una moneda que no existe no cuenta.
        progress = GameRules.recordWin(progress, 17, setOf(5))
        assertEquals(3, progress.coinsEarned)
    }

    @Test
    fun `los niveles nuevos se festejan una sola vez`() {
        val progress = GameProgress()
        assertEquals(listOf(16, 17), GameRules.newLevels(progress, listOf(16, 17)))
        assertEquals(listOf(17), GameRules.newLevels(GameRules.markSeen(progress, listOf(16)), listOf(16, 17)))
    }
}
