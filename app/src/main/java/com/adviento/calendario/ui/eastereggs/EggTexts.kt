package com.adviento.calendario.ui.eastereggs

import androidx.annotation.StringRes
import com.adviento.calendario.R
import com.adviento.calendario.model.EasterEggId

/** Nombre, texto de encontrado y pista de cada easter egg (Encontrados y Tester). */
data class EggTexts(@param:StringRes val name: Int, @param:StringRes val found: Int, @param:StringRes val hint: Int)

fun EasterEggId.texts(): EggTexts = when (this) {
    EasterEggId.BlackCat -> EggTexts(R.string.egg_black_cat_name, R.string.egg_black_cat_found, R.string.egg_black_cat_hint)
    EasterEggId.Pigeon -> EggTexts(R.string.egg_pigeon_name, R.string.egg_pigeon_found, R.string.egg_pigeon_hint)
    EasterEggId.Wire -> EggTexts(R.string.egg_wire_name, R.string.egg_wire_found, R.string.egg_wire_hint)
    EasterEggId.Roma -> EggTexts(R.string.egg_roma_name, R.string.egg_roma_found, R.string.egg_roma_hint)
    EasterEggId.Uiiai -> EggTexts(R.string.egg_uiiai_name, R.string.egg_uiiai_found, R.string.egg_uiiai_hint)
    EasterEggId.Granny -> EggTexts(R.string.egg_granny_name, R.string.egg_granny_found, R.string.egg_granny_hint)
    EasterEggId.Cockroach -> EggTexts(R.string.egg_cockroach_name, R.string.egg_cockroach_found, R.string.egg_cockroach_hint)
    EasterEggId.SadCat -> EggTexts(R.string.egg_sadcat_name, R.string.egg_sadcat_found, R.string.egg_sadcat_hint)
    EasterEggId.Alexa -> EggTexts(R.string.egg_alexa_name, R.string.egg_alexa_found, R.string.egg_alexa_hint)
    EasterEggId.Rocks -> EggTexts(R.string.egg_rocks_name, R.string.egg_rocks_found, R.string.egg_rocks_hint)
    EasterEggId.ClapCat -> EggTexts(R.string.egg_clapcat_name, R.string.egg_clapcat_found, R.string.egg_clapcat_hint)
    EasterEggId.Coffee -> EggTexts(R.string.egg_coffee_name, R.string.egg_coffee_found, R.string.egg_coffee_hint)
    EasterEggId.Burger -> EggTexts(R.string.egg_burger_name, R.string.egg_burger_found, R.string.egg_burger_hint)
    EasterEggId.Owl -> EggTexts(R.string.egg_owl_name, R.string.egg_owl_found, R.string.egg_owl_hint)
    EasterEggId.Orange -> EggTexts(R.string.egg_orange_name, R.string.egg_orange_found, R.string.egg_orange_hint)
    EasterEggId.Cassie -> EggTexts(R.string.egg_cassie_name, R.string.egg_cassie_found, R.string.egg_cassie_hint)
    EasterEggId.Headphones -> EggTexts(R.string.egg_headphones_name, R.string.egg_headphones_found, R.string.egg_headphones_hint)
    EasterEggId.DancingCat -> EggTexts(R.string.egg_dancing_cat_name, R.string.egg_dancing_cat_found, R.string.egg_dancing_cat_hint)
    EasterEggId.Capybara -> EggTexts(R.string.egg_capybara_name, R.string.egg_capybara_found, R.string.egg_capybara_hint)
    EasterEggId.Sheep -> EggTexts(R.string.egg_sheep_name, R.string.egg_sheep_found, R.string.egg_sheep_hint)
    EasterEggId.Raccoon -> EggTexts(R.string.egg_raccoon_name, R.string.egg_raccoon_found, R.string.egg_raccoon_hint)
    EasterEggId.Piano -> EggTexts(R.string.egg_piano_name, R.string.egg_piano_found, R.string.egg_piano_hint)
    EasterEggId.Sunflower -> EggTexts(R.string.egg_sunflower_name, R.string.egg_sunflower_found, R.string.egg_sunflower_hint)
    EasterEggId.Monkey -> EggTexts(R.string.egg_monkey_name, R.string.egg_monkey_found, R.string.egg_monkey_hint)
    EasterEggId.Duck -> EggTexts(R.string.egg_duck_name, R.string.egg_duck_found, R.string.egg_duck_hint)
    EasterEggId.CapDuck -> EggTexts(R.string.egg_capduck_name, R.string.egg_capduck_found, R.string.egg_capduck_hint)
    EasterEggId.Heartbroken -> EggTexts(R.string.egg_heartbroken_name, R.string.egg_heartbroken_found, R.string.egg_heartbroken_hint)
    EasterEggId.Ghost -> EggTexts(R.string.egg_ghost_name, R.string.egg_ghost_found, R.string.egg_ghost_hint)
    EasterEggId.PumpkinCats -> EggTexts(R.string.egg_pumpkin_name, R.string.egg_pumpkin_found, R.string.egg_pumpkin_hint)
    EasterEggId.Platypus -> EggTexts(R.string.egg_platypus_name, R.string.egg_platypus_found, R.string.egg_platypus_hint)
    EasterEggId.CocoCats -> EggTexts(R.string.egg_coco_name, R.string.egg_coco_found, R.string.egg_coco_hint)
    EasterEggId.LostRiders -> EggTexts(R.string.egg_riders_name, R.string.egg_riders_found, R.string.egg_riders_hint)
    EasterEggId.ImpatientDoor -> EggTexts(R.string.egg_door_name, R.string.egg_door_found, R.string.egg_door_hint)
}
