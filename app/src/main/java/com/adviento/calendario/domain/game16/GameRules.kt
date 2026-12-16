package com.adviento.calendario.domain.game16

import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import com.adviento.calendario.model.game16.GameProgress
import com.adviento.calendario.model.game16.LevelRecord
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.FurnitureSource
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
     * sin repetir, así volver a jugar solo da las que faltaban. La primera vez da, además, adornos al azar.
     */
    fun recordWin(progress: GameProgress, day: Int, coins: Set<Int>, random: Random = Random.Default): GameProgress {
        val old = progress.level(day)
        val valid = coins.filterTo(HashSet()) { it in 0 until PlatformerLevels.COINS_PER_LEVEL }
        val record = LevelRecord(won = true, coins = old.coins + valid, decor = decorFor(progress, day, random))
        return progress.copy(levels = progress.levels + (day to record))
    }

    /**
     * Todos los adornos que dan los niveles, con los repetidos (5 estantes, 6 mesadas...). La alfombra grande
     * cuenta como uno: figura su parte del centro y se reciben todas juntas.
     */
    val allDecor: List<FurnitureKind> = FurnitureKind.entries
        .filter { it.source == FurnitureSource.Level && (!it.isCarpetPiece || it == FurnitureKind.CarpetCenter) }
        .flatMap { kind -> List(if (kind.isCarpetPiece) 1 else kind.copies) { kind } }

    /**
     * Los adornos de [day]: los que ya dio o, si es la primera vez, una parte igual de los que quedan entre
     * los niveles que faltan. En cualquier orden que se jueguen, con el último no queda ninguno.
     */
    private fun decorFor(progress: GameProgress, day: Int, random: Random): List<FurnitureKind> {
        val given = progress.level(day).decor
        if (given.isNotEmpty()) return given
        val left = allDecor.toMutableList()
        progress.levels.values.flatMap { it.decor }.forEach(left::remove)
        val levelsLeft = PlatformerLevels.days.count { progress.level(it).decor.isEmpty() }.coerceAtLeast(1)
        return left.shuffled(random).take((left.size + levelsLeft - 1) / levelsLeft)
    }

    /** Todo lo que se tiene para la casa y cuántos de cada uno: lo viejo, lo de la máquina y lo de los niveles. */
    fun ownedFurniture(progress: GameProgress): Map<FurnitureKind, Int> = buildMap {
        for (kind in FurnitureKind.entries) if (kind.source == FurnitureSource.Old) put(kind, kind.copies)
        for (kind in progress.furniture) put(kind, 1)
        for (kind in progress.levels.values.flatMap { it.decor }) {
            if (kind.isCarpetPiece) {
                for (piece in FurnitureKind.entries) if (piece.isCarpetPiece) put(piece, piece.copies)
            } else {
                put(kind, (this[kind] ?: 0) + 1)
            }
        }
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
        return FurnitureKind.machine.filter { it.day <= last && it !in progress.furniture }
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
