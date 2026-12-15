package com.adviento.calendario.ui.components.game16

import androidx.annotation.StringRes
import com.adviento.calendario.R
import com.adviento.calendario.model.house.FurnitureKind

/** Nombre de cada mueble (casa y máquina de monedas). */
@get:StringRes
val FurnitureKind.label: Int
    get() = when (this) {
        FurnitureKind.Bed -> R.string.house_furniture_bed
        FurnitureKind.Nightstand -> R.string.house_furniture_nightstand
        FurnitureKind.CatBed -> R.string.house_furniture_cat_bed
        FurnitureKind.Fridge -> R.string.house_furniture_fridge
        FurnitureKind.Stove -> R.string.house_furniture_stove
        FurnitureKind.CatBowls -> R.string.house_furniture_cat_bowls
        FurnitureKind.Washer -> R.string.house_furniture_washer
        FurnitureKind.Toilet -> R.string.house_furniture_toilet
        FurnitureKind.Sink -> R.string.house_furniture_sink
        FurnitureKind.Shower -> R.string.house_furniture_shower
        FurnitureKind.DiningTable -> R.string.house_furniture_dining_table
        FurnitureKind.Sofa -> R.string.house_furniture_sofa
        FurnitureKind.Armchair -> R.string.house_furniture_armchair
        FurnitureKind.Tv -> R.string.house_furniture_tv
        FurnitureKind.Bookcase -> R.string.house_furniture_bookcase
        FurnitureKind.Desk -> R.string.house_furniture_desk
        FurnitureKind.Bookbinding -> R.string.house_furniture_bookbinding
        FurnitureKind.Wardrobe -> R.string.house_furniture_wardrobe
        FurnitureKind.Mirror -> R.string.house_furniture_mirror
        FurnitureKind.Vanity -> R.string.house_furniture_vanity
        FurnitureKind.EggChair -> R.string.house_furniture_egg_chair
        FurnitureKind.CatTower -> R.string.house_furniture_cat_tower
        FurnitureKind.AvocadoTree -> R.string.house_furniture_avocado_tree
        FurnitureKind.Pool -> R.string.house_furniture_pool
        FurnitureKind.Lounger -> R.string.house_furniture_lounger
        FurnitureKind.Counter -> R.string.house_furniture_counter
        FurnitureKind.ChristmasTree -> R.string.house_furniture_christmas_tree
    }
