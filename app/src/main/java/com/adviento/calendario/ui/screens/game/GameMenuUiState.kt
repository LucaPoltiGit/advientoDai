package com.adviento.calendario.ui.screens.game

/** Un nivel del menú: [coins] es cuántas de sus 3 monedas se juntaron. [fresh]: se habilitó y todavía no se había visto. */
data class LevelEntry(val day: Int, val unlocked: Boolean, val won: Boolean, val coins: Int, val fresh: Boolean)

data class GameMenuUiState(
    val loading: Boolean = true,
    val levels: List<LevelEntry> = emptyList(),
    /** Monedas para usar en la máquina. */
    val coins: Int = 0,
    val furnitureWon: Int = 0,
)
