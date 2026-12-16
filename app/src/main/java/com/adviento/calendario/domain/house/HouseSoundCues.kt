package com.adviento.calendario.domain.house

import com.adviento.calendario.domain.game16.GameSound
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.Resident

/** Qué suena cuando se abre la animación de alguien usando un mueble. */
object HouseSoundCues {

    private val sleepy = setOf(
        FurnitureKind.Bed, FurnitureKind.CatBed, FurnitureKind.Sofa, FurnitureKind.EggChair,
        FurnitureKind.Lounger, FurnitureKind.Armchair,
    )

    /** Los que siguen sonando mientras la ventanita está abierta. */
    val repeating = setOf(
        GameSound.Purr, GameSound.UseShower, GameSound.UseWasher, GameSound.UseWater, GameSound.UseTv,
        GameSound.UseSleep, GameSound.UseSplash,
    )

    fun use(resident: Resident, kind: FurnitureKind): GameSound = when {
        resident.isCat && kind in sleepy -> GameSound.Purr
        resident.isCat && kind == FurnitureKind.CatBowls -> GameSound.UseEat
        resident.isCat -> GameSound.Meow
        else -> when (kind) {
            FurnitureKind.Bed, FurnitureKind.EggChair, FurnitureKind.Lounger -> GameSound.UseSleep
            FurnitureKind.Fridge -> GameSound.UseFridge
            FurnitureKind.Toilet -> GameSound.UseToilet
            FurnitureKind.Shower -> GameSound.UseShower
            FurnitureKind.Washer -> GameSound.UseWasher
            FurnitureKind.Sink -> GameSound.UseWater
            FurnitureKind.Tv -> GameSound.UseTv
            FurnitureKind.DiningTable, FurnitureKind.Stove -> GameSound.UseEat
            FurnitureKind.Pool -> GameSound.UseSplash
            FurnitureKind.Counter -> GameSound.UseMate
            else -> GameSound.UseGeneric
        }
    }
}
