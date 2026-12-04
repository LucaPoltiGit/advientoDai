package com.adviento.calendario.domain.tree

import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeUnlockPolicyTest {
    private val policy = TreeUnlockPolicy(forceUnlock = false)
    private val opened = DayProgress(openedAt = Instant.parse("2026-12-08T03:00:00Z"))

    @Test
    fun `la pestana aparece recien con la puerta del 8 habilitada`() {
        assertFalse(policy.isTabVisible((1..7).toSet()))
        assertTrue(policy.isTabVisible((1..8).toSet()))
    }

    @Test
    fun `solo suman las puertas abiertas del 8 en adelante`() {
        val progress = AdventProgress().with(3, opened).with(8, opened).with(11, opened)
        assertEquals(listOf(8, 11), policy.earnedKits(progress).map { it.day })
    }

    @Test
    fun `forzado muestra la pestana y todos los paquetes`() {
        val forced = TreeUnlockPolicy(forceUnlock = true)
        assertTrue(forced.isTabVisible(emptySet()))
        assertEquals(TreeCatalog.kits, forced.earnedKits(AdventProgress()))
    }
}
