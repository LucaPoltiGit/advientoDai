package com.adviento.calendario.ui.components

import androidx.annotation.StringRes
import com.adviento.calendario.R
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.PuzzleGame

/** Nombre del minijuego, para el detalle del día y el Tester. */
@StringRes
fun PuzzleGame.titleRes(): Int = when (this) {
    PuzzleGame.Swap -> R.string.hint_swap_title
    PuzzleGame.Memory -> R.string.hint_memory_title
    PuzzleGame.Simon -> R.string.hint_simon_title
    PuzzleGame.Connect -> R.string.hint_connect_title
}

/** Nombre del tipo de pista: adivinanza, ahorcado o el juego del puzzle. */
@StringRes
fun DayHint.kindRes(): Int = when (this) {
    is DayHint.Riddle -> R.string.hint_riddle_title
    is DayHint.Hangman -> R.string.hint_hangman_title
    is DayHint.Puzzle -> game.titleRes()
}
