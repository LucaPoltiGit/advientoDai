package com.adviento.calendario.ui.screens.house.components

import androidx.annotation.StringRes
import com.adviento.calendario.R
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.RoomId

@get:StringRes
val RoomId.label: Int
    get() = when (this) {
        RoomId.Bedroom -> R.string.house_room_bedroom
        RoomId.Living -> R.string.house_room_living
        RoomId.Study -> R.string.house_room_study
        RoomId.Bathroom -> R.string.house_room_bathroom
        RoomId.Yard -> R.string.house_room_yard
    }

@get:StringRes
val FloorStyle.label: Int
    get() = when (this) {
        FloorStyle.WoodLight -> R.string.house_floor_wood_light
        FloorStyle.WoodDark -> R.string.house_floor_wood_dark
        FloorStyle.TileWhite -> R.string.house_floor_tile_white
        FloorStyle.TileChecker -> R.string.house_floor_tile_checker
        FloorStyle.CarpetPink -> R.string.house_floor_carpet_pink
        FloorStyle.Stone -> R.string.house_floor_stone
        FloorStyle.Grass -> R.string.house_floor_grass
    }
