package com.adviento.calendario.domain.game16

import com.adviento.calendario.model.game16.GameProgress
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.FurnitureSource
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
    fun `los adornos se reparten parejo y con el ultimo nivel no queda ninguno`() {
        for (seed in 0 until 20) {
            val random = kotlin.random.Random(seed)
            var progress = GameProgress()
            for (day in (16..24).shuffled(random)) {
                progress = GameRules.recordWin(progress, day, emptySet(), random)
                assertTrue(progress.level(day).decor.size in 4..5)
                // Volver a ganar no da más.
                assertEquals(progress, GameRules.recordWin(progress, day, emptySet(), random))
            }
            assertEquals(GameRules.allDecor.sorted(), progress.levels.values.flatMap { it.decor }.sorted())
        }
        assertEquals(41, GameRules.allDecor.size)
    }

    @Test
    fun `con todos los niveles se tiene el maximo de cada adorno`() {
        var progress = GameProgress()
        for (day in 16..24) progress = GameRules.recordWin(progress, day, emptySet())
        val owned = GameRules.ownedFurniture(progress)
        for (kind in FurnitureKind.entries.filter { it.source != FurnitureSource.Machine }) assertEquals(kind.name, kind.copies, owned[kind])
        assertTrue(GameRules.prizePool(progress, (16..24).toList()).all { it.source == FurnitureSource.Machine })
    }

    @Test
    fun `los niveles nuevos se festejan una sola vez`() {
        val progress = GameProgress()
        assertEquals(listOf(16, 17), GameRules.newLevels(progress, listOf(16, 17)))
        assertEquals(listOf(17), GameRules.newLevels(GameRules.markSeen(progress, listOf(16)), listOf(16, 17)))
    }
}

class PachinkoTest {

    @Test
    fun `la moneda siempre termina en un casillero y caen en todos`() {
        val board = PachinkoBoard()
        val landed = HashSet<Int>()
        for (seed in 0 until 200) {
            val random = kotlin.random.Random(seed)
            val drop = PachinkoDrop(board, random.nextFloat() * board.width, random)
            var time = 0f
            while (drop.ball.landedSlot == null && time < 20f) {
                drop.update(1f / 60f)
                time += 1f / 60f
            }
            val slot = drop.ball.landedSlot
            assertTrue("semilla $seed", slot != null)
            landed += slot!!.also { assertTrue(it in 0 until board.slots) }
        }
        assertEquals((0 until board.slots).toSet(), landed)
    }

    @Test
    fun `soltada en el borde no cae siempre derecho al casillero de ese costado`() {
        val board = PachinkoBoard()
        for (startX in listOf(0f, board.width)) {
            val landed = (0 until 200).map { seed ->
                val drop = PachinkoDrop(board, startX, kotlin.random.Random(seed))
                var time = 0f
                while (drop.ball.landedSlot == null && time < 20f) {
                    drop.update(1f / 60f)
                    time += 1f / 60f
                }
                checkNotNull(drop.ball.landedSlot) { "semilla $seed" }
            }
            val sameSide = landed.count { it == board.slotAt(startX) }
            println("borde $startX: ${landed.groupingBy { it }.eachCount().toSortedMap()}")
            assertTrue("desde $startX cayeron $sameSide de 200 derecho", sameSide < 120)
            assertTrue(landed.toSet().size >= 3)
        }
    }

    @Test
    fun `los premios son de los niveles abiertos y no se repiten los ganados`() {
        val progress = GameProgress(furniture = listOf(com.adviento.calendario.model.house.FurnitureKind.Bed))
        val pool = GameRules.prizePool(progress, listOf(16, 17))
        assertTrue(pool.all { it.day <= 17 })
        assertFalse(com.adviento.calendario.model.house.FurnitureKind.Bed in pool)
        assertEquals(5, pool.size)
        val slots = GameRules.slotPrizes(pool.take(2), 5, kotlin.random.Random(1))
        assertEquals(5, slots.size)
        assertEquals(2, slots.toSet().size)
    }

    @Test
    fun `cada mueble cuesta una moneda`() {
        val kind = com.adviento.calendario.model.house.FurnitureKind.Sofa
        assertEquals(null, GameRules.spendCoin(GameProgress(), kind))
        val rich = GameRules.giftCoins(GameProgress(), 2)
        val after = checkNotNull(GameRules.spendCoin(rich, kind))
        assertEquals(1, after.coinsAvailable)
        assertEquals(listOf(kind), after.furniture)
        assertEquals(null, GameRules.spendCoin(after, kind))
    }
}
