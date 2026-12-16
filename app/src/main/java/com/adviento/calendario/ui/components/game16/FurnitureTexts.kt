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
        FurnitureKind.OldMattress -> R.string.house_furniture_old_mattress
        FurnitureKind.OldCrate -> R.string.house_furniture_old_crate
        FurnitureKind.OldCardboard -> R.string.house_furniture_old_cardboard
        FurnitureKind.OldStove -> R.string.house_furniture_old_stove
        FurnitureKind.OldFridge -> R.string.house_furniture_old_fridge
        FurnitureKind.OldArmchair -> R.string.house_furniture_old_armchair
        FurnitureKind.OldTv -> R.string.house_furniture_old_tv
        FurnitureKind.OldTable -> R.string.house_furniture_old_table
        FurnitureKind.OldToilet -> R.string.house_furniture_old_toilet
        FurnitureKind.OldChair -> R.string.house_furniture_old_chair
        FurnitureKind.FloorLamp -> R.string.house_furniture_floor_lamp
        FurnitureKind.Basket -> R.string.house_furniture_basket
        FurnitureKind.Pouf -> R.string.house_furniture_pouf
        FurnitureKind.Scratcher -> R.string.house_furniture_scratcher
        FurnitureKind.RoundRug -> R.string.house_furniture_round_rug
        FurnitureKind.SmallRug -> R.string.house_furniture_small_rug
        FurnitureKind.Plant -> R.string.house_furniture_plant
        FurnitureKind.Books -> R.string.house_furniture_books
        FurnitureKind.Gift -> R.string.house_furniture_gift
        FurnitureKind.YarnBall -> R.string.house_furniture_yarn_ball
        FurnitureKind.Plates -> R.string.house_furniture_plates
        FurnitureKind.Cutlery -> R.string.house_furniture_cutlery
        FurnitureKind.FruitBasket -> R.string.house_furniture_fruit_basket
        FurnitureKind.Towels -> R.string.house_furniture_towels
        FurnitureKind.WaterBottle -> R.string.house_furniture_water_bottle
        FurnitureKind.Thermos -> R.string.house_furniture_thermos
        FurnitureKind.CatPainting -> R.string.house_furniture_cat_painting
        FurnitureKind.Clock -> R.string.house_furniture_clock
        FurnitureKind.LightString -> R.string.house_furniture_light_string
        FurnitureKind.RoundMirror -> R.string.house_furniture_round_mirror
        FurnitureKind.PlantShelf -> R.string.house_furniture_plant_shelf
        FurnitureKind.Bunting -> R.string.house_furniture_bunting
        FurnitureKind.Window -> R.string.house_furniture_window
        FurnitureKind.Wreath -> R.string.house_furniture_wreath
        FurnitureKind.Poster -> R.string.house_furniture_poster
        FurnitureKind.CeilingLamp -> R.string.house_furniture_ceiling_lamp
        FurnitureKind.Rack -> R.string.house_furniture_rack
        FurnitureKind.Shelf -> R.string.house_furniture_shelf
        FurnitureKind.PlainCounter -> R.string.house_furniture_plain_counter
        FurnitureKind.CornerCounter -> R.string.house_furniture_corner_counter
        FurnitureKind.CarpetNorthWest -> R.string.house_furniture_carpet_north_west
        FurnitureKind.CarpetNorth -> R.string.house_furniture_carpet_north
        FurnitureKind.CarpetNorthEast -> R.string.house_furniture_carpet_north_east
        FurnitureKind.CarpetWest -> R.string.house_furniture_carpet_west
        FurnitureKind.CarpetCenter -> R.string.house_furniture_carpet_center
        FurnitureKind.CarpetEast -> R.string.house_furniture_carpet_east
        FurnitureKind.CarpetSouthWest -> R.string.house_furniture_carpet_south_west
        FurnitureKind.CarpetSouth -> R.string.house_furniture_carpet_south
        FurnitureKind.CarpetSouthEast -> R.string.house_furniture_carpet_south_east
    }
