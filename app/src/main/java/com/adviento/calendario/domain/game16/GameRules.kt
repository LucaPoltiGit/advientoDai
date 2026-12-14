package com.adviento.calendario.domain.game16

import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import com.adviento.calendario.model.game16.GameProgress
import com.adviento.calendario.model.game16.LevelRecord
import com.adviento.calendario.model.house.FurnitureKind
import kotlin.random.Random

/** Qué niveles se pueden jugar y cómo se guarda lo ganado. */
object GameRules {

    /**
     * Cada nivel se habilita con la puerta de su día (el mismo reloj que el calendario, así el Tester
     * simulando un día también los abre). [forceUnlock] los abre todos para probar.
     */
    fun unlockedLevels(unlockedDays: Set<Int>, forceUnlock: Boolean): List<Int> =
        PlatformerLevels.days.filter { forceUnlock || it in unlockedDays }

    /** ¿Se ve el juego? Desde que se habilita el primer nivel. */
    fun isGameVisible(unlockedDays: Set<Int>, forceUnlock: Boolean) =
        forceUnlock || PlatformerLevels.FIRST_DAY in unlockedDays

    /**
     * Llegó a la meta de [day] con las monedas [coins] (por número, 0 a 2): se suman a las de antes
     * sin repetir, así volver a jugar solo da las que faltaban.
     */
    fun recordWin(progress: GameProgress, day: Int, coins: Set<Int>): GameProgress {
        val old = progress.level(day)
        val valid = coins.filterTo(HashSet()) { it in 0 until PlatformerLevels.COINS_PER_LEVEL }
        return progress.copy(levels = progress.levels + (day to LevelRecord(won = true, coins = old.coins + valid)))
    }

    /** Niveles habilitados que todavía no se mostraron como nuevos. */
    fun newLevels(progress: GameProgress, unlocked: List<Int>): List<Int> = unlocked.filter { it !in progress.seenLevels }

    fun markSeen(progress: GameProgress, levels: Collection<Int>) = progress.copy(seenLevels = progress.seenLevels + levels)

    /**
     * Los muebles que puede dar la máquina: los de los niveles ya habilitados (cada mueble es de un día)
     * que todavía no se ganaron, en el orden en que se ganan.
     */
    fun prizePool(progress: GameProgress, unlockedLevels: List<Int>): List<FurnitureKind> {
        val last = unlockedLevels.maxOrNull() ?: return emptyList()
        return FurnitureKind.entries.filter { it.day <= last && it !in progress.furniture }
    }

    /**
     * Los muebles que se ven en los [slots] casilleros: hasta [slots] distintos del [pool] al azar; si hay
     * menos, se repiten.
     */
    fun slotPrizes(pool: List<FurnitureKind>, slots: Int, random: Random): List<FurnitureKind> {
        if (pool.isEmpty()) return emptyList()
        val picked = pool.shuffled(random).take(slots)
        return List(slots) { picked[it % picked.size] }
    }

    /** Gasta una moneda y suma [kind] a los muebles ganados; `null` si no hay monedas o ya lo tenía. */
    fun spendCoin(progress: GameProgress, kind: FurnitureKind): GameProgress? {
        if (progress.coinsAvailable <= 0 || kind in progress.furniture) return null
        return progress.copy(coinsSpent = progress.coinsSpent + 1, furniture = progress.furniture + kind)
    }

    /** Monedas de regalo (solo el Tester, para probar la máquina). */
    fun giftCoins(progress: GameProgress, coins: Int) = progress.copy(bonusCoins = progress.bonusCoins + coins)
}
