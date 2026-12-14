package com.adviento.calendario.ui.screens.house.components

import androidx.annotation.StringRes
import com.adviento.calendario.R
import com.adviento.calendario.domain.house.ResidentBubble
import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.Resident

/** Texto del globito de [resident]. */
@StringRes
fun ResidentBubble.text(resident: Resident): Int = when (this) {
    ResidentBubble.CantReach -> R.string.house_resident_cant_reach
    is ResidentBubble.Using -> useText(kind, resident.isCat)
}

/** Lo que hace Dai (o un gato, si [cat]) con cada mueble. */
@StringRes
fun useText(kind: FurnitureKind, cat: Boolean): Int = when (kind) {
    FurnitureKind.Bed -> if (cat) R.string.house_use_bed_cat else R.string.house_use_bed_person
    FurnitureKind.Nightstand -> if (cat) R.string.house_use_nightstand_cat else R.string.house_use_nightstand_person
    FurnitureKind.CatBed -> if (cat) R.string.house_use_cat_bed_cat else R.string.house_use_cat_bed_person
    FurnitureKind.Fridge -> if (cat) R.string.house_use_fridge_cat else R.string.house_use_fridge_person
    FurnitureKind.Stove -> if (cat) R.string.house_use_stove_cat else R.string.house_use_stove_person
    FurnitureKind.CatBowls -> if (cat) R.string.house_use_cat_bowls_cat else R.string.house_use_cat_bowls_person
    FurnitureKind.Washer -> if (cat) R.string.house_use_washer_cat else R.string.house_use_washer_person
    FurnitureKind.Toilet -> if (cat) R.string.house_use_toilet_cat else R.string.house_use_toilet_person
    FurnitureKind.Sink -> if (cat) R.string.house_use_sink_cat else R.string.house_use_sink_person
    FurnitureKind.Shower -> if (cat) R.string.house_use_shower_cat else R.string.house_use_shower_person
    FurnitureKind.DiningTable -> if (cat) R.string.house_use_dining_table_cat else R.string.house_use_dining_table_person
    FurnitureKind.Sofa -> if (cat) R.string.house_use_sofa_cat else R.string.house_use_sofa_person
    FurnitureKind.Armchair -> if (cat) R.string.house_use_armchair_cat else R.string.house_use_armchair_person
    FurnitureKind.Tv -> if (cat) R.string.house_use_tv_cat else R.string.house_use_tv_person
    FurnitureKind.Bookcase -> if (cat) R.string.house_use_bookcase_cat else R.string.house_use_bookcase_person
    FurnitureKind.Desk -> if (cat) R.string.house_use_desk_cat else R.string.house_use_desk_person
    FurnitureKind.Bookbinding -> if (cat) R.string.house_use_bookbinding_cat else R.string.house_use_bookbinding_person
    FurnitureKind.Wardrobe -> if (cat) R.string.house_use_wardrobe_cat else R.string.house_use_wardrobe_person
    FurnitureKind.Mirror -> if (cat) R.string.house_use_mirror_cat else R.string.house_use_mirror_person
    FurnitureKind.Vanity -> if (cat) R.string.house_use_vanity_cat else R.string.house_use_vanity_person
    FurnitureKind.EggChair -> if (cat) R.string.house_use_egg_chair_cat else R.string.house_use_egg_chair_person
    FurnitureKind.CatTower -> if (cat) R.string.house_use_cat_tower_cat else R.string.house_use_cat_tower_person
    FurnitureKind.AvocadoTree -> if (cat) R.string.house_use_avocado_tree_cat else R.string.house_use_avocado_tree_person
    FurnitureKind.Pool -> if (cat) R.string.house_use_pool_cat else R.string.house_use_pool_person
    FurnitureKind.Lounger -> if (cat) R.string.house_use_lounger_cat else R.string.house_use_lounger_person
    FurnitureKind.Counter -> if (cat) R.string.house_use_counter_cat else R.string.house_use_counter_person
}

/** El personaje del juego con el que se dibuja (las mismas imágenes). */
val Resident.character: PlatformerCharacter
    get() = when (this) {
        Resident.Dai -> PlatformerCharacter.Dai
        Resident.Pistacho -> PlatformerCharacter.Pistacho
        Resident.Almendra -> PlatformerCharacter.Almendra
    }

@get:StringRes
val Resident.label: Int
    get() = when (this) {
        Resident.Dai -> R.string.platformer_character_dai
        Resident.Pistacho -> R.string.platformer_character_pistacho
        Resident.Almendra -> R.string.platformer_character_almendra
    }
