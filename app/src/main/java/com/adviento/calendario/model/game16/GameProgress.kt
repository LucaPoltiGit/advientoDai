package com.adviento.calendario.model.game16

import com.adviento.calendario.model.house.FurnitureKind
import kotlinx.serialization.Serializable

/**
 * Lo jugado en un nivel: si se llegó a la meta, qué monedas se juntaron alguna vez (0, 1 y 2) y qué adornos
 * dio la primera vez que se terminó.
 */
@Serializable
data class LevelRecord(
    val won: Boolean = false,
    val coins: Set<Int> = emptySet(),
    val decor: List<FurnitureKind> = emptyList(),
)

/**
 * El progreso del juego del 16: niveles (por día), monedas gastadas en la máquina y muebles ganados,
 * en el orden en que salieron. Se guarda aparte del calendario.
 */
@Serializable
data class GameProgress(
    val levels: Map<Int, LevelRecord> = emptyMap(),
    val coinsSpent: Int = 0,
    val furniture: List<FurnitureKind> = emptyList(),
    /** Niveles que ya se vieron habilitados en el menú (para festejar los nuevos). */
    val seenLevels: Set<Int> = emptySet(),
    /** Monedas regaladas desde el Tester para probar la máquina. */
    val bonusCoins: Int = 0,
) {
    val coinsEarned: Int get() = levels.values.sumOf { it.coins.size }
    val coinsAvailable: Int get() = (coinsEarned + bonusCoins - coinsSpent).coerceAtLeast(0)

    fun level(day: Int): LevelRecord = levels[day] ?: LevelRecord()
}
