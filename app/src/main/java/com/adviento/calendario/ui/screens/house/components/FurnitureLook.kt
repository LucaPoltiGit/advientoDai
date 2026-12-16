package com.adviento.calendario.ui.screens.house.components

import androidx.compose.ui.geometry.Offset
import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FurnitureKind

/** El dibujo llena justo sus celdas y se apoya en su borde: puesto al lado de otro igual, empalman. */
val FurnitureKind.fillsCells: Boolean
    get() = isCarpetPiece || this == FurnitureKind.PlainCounter || this == FurnitureKind.CornerCounter

/** Cuánto del ancho de sus celdas ocupa el dibujo, en proporción con Dai. */
val FurnitureKind.spriteScale: Float
    get() = when (this) {
        // La copa sobresale de su lugar en el piso.
        FurnitureKind.AvocadoTree -> 1.7f
        FurnitureKind.Toilet -> 0.7f
        FurnitureKind.Counter -> 0.72f
        FurnitureKind.OldTable -> 0.65f
        FurnitureKind.OldTv -> 0.8f
        FurnitureKind.OldToilet -> 0.85f
        FurnitureKind.OldChair -> 0.9f
        FurnitureKind.FloorLamp, FurnitureKind.Basket, FurnitureKind.Pouf -> 0.85f
        FurnitureKind.Scratcher -> 0.8f
        FurnitureKind.SmallRug -> 0.75f
        FurnitureKind.Plant -> 0.65f
        FurnitureKind.Books, FurnitureKind.Plates, FurnitureKind.Towels, FurnitureKind.Thermos -> 0.5f
        FurnitureKind.Gift -> 0.55f
        FurnitureKind.FruitBasket -> 0.6f
        FurnitureKind.YarnBall -> 0.4f
        FurnitureKind.Cutlery -> 0.32f
        FurnitureKind.WaterBottle -> 0.23f
        FurnitureKind.Clock, FurnitureKind.RoundMirror -> 0.85f
        FurnitureKind.Window, FurnitureKind.Rack -> 0.92f
        FurnitureKind.CatPainting, FurnitureKind.Wreath, FurnitureKind.CeilingLamp -> 0.95f
        else -> 1f
    }

/**
 * Dónde se apoya lo que va en el lugar [spot] de este mueble, en fracciones de su dibujo (el centro de abajo de
 * la cosa). Hay tantos como `FurnitureKind.spots`, de atrás hacia adelante.
 */
fun FurnitureKind.spotAt(spot: Int, facing: Facing): Offset {
    val side = facing == Facing.Left || facing == Facing.Right
    val all = when (this) {
        FurnitureKind.DiningTable ->
            if (side) listOf(Offset(0.4f, 0.22f), Offset(0.63f, 0.22f), Offset(0.36f, 0.42f), Offset(0.66f, 0.42f))
            else listOf(Offset(0.32f, 0.32f), Offset(0.68f, 0.32f), Offset(0.27f, 0.47f), Offset(0.73f, 0.47f))
        FurnitureKind.OldTable -> listOf(Offset(0.3f, 0.17f), Offset(0.7f, 0.17f))
        FurnitureKind.PlainCounter ->
            if (side) listOf(Offset(0.5f, 0.2f), Offset(0.5f, 0.38f), Offset(0.5f, 0.56f))
            else listOf(Offset(0.18f, 0.28f), Offset(0.5f, 0.28f), Offset(0.82f, 0.28f))
        FurnitureKind.CornerCounter -> listOf(Offset(0.5f, 0.29f))
        FurnitureKind.Shelf -> listOf(Offset(0.2f, 0.24f), Offset(0.5f, 0.24f), Offset(0.8f, 0.24f))
        FurnitureKind.Rack -> listOf(0.15f, 0.48f, 0.82f).flatMap { listOf(Offset(0.31f, it), Offset(0.69f, it)) }
        else -> listOf(Offset(0.5f, 0.1f))
    }
    return all[spot.coerceIn(all.indices)]
}
