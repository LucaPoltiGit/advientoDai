package com.adviento.calendario.ui.components

import androidx.annotation.StringRes
import com.adviento.calendario.R
import com.adviento.calendario.model.DayProgress

enum class DoorStatus { Locked, Available, Opened, Revealed }

fun doorStatus(progress: DayProgress, unlocked: Boolean): DoorStatus = when {
    progress.isRevealed -> DoorStatus.Revealed
    progress.isOpened -> DoorStatus.Opened
    unlocked -> DoorStatus.Available
    else -> DoorStatus.Locked
}

@StringRes
fun DoorStatus.labelRes(): Int = when (this) {
    DoorStatus.Locked -> R.string.door_locked
    DoorStatus.Available -> R.string.door_available
    DoorStatus.Opened -> R.string.door_opened
    DoorStatus.Revealed -> R.string.door_revealed
}
