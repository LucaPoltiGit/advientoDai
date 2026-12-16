package com.adviento.calendario.ui.eastereggs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.adviento.calendario.ui.components.AppImage
import com.adviento.calendario.ui.components.ImageSource
import com.adviento.calendario.ui.eastereggs.art.EggPose

/** Cada personaje se puede reemplazar dejando `assets/eggs/<archivo>.webp` con fondo transparente. */
enum class EggSprite(val file: String) {
    PistachoPeeking("pistacho_asomado"),
    PistachoWalking("pistacho"),
    Almendra("almendra"),
    GrayCat("gato_gris"),
    Uiiai("gato_uiiai"),
    Pigeon("palomita"),
    Cockroach("cucaracha"),
    Wire("cable"),
    Roma("roma"),
    Hay("fardito"),
    Bowl("plato"),
    Granny("abuela"),
    Cane("baston"),
    Alexa("alexa"),
    Rock("piedra"),
    ClapCat("gato_negro"),
    Owl("buho"),
    Orange("naranja"),
    Fly("mosca"),
    Cassie("cassie"),
    Apple("manzana"),
    Soap("jabon"),
    WhiteCat("gato_blanco"),
    Mate("mate"),
    Speakers("equipo_musica"),
    PlatypusHat("perry_gorro"),
}

@Composable
fun EggSpriteImage(
    sprite: EggSprite,
    modifier: Modifier = Modifier,
    pose: EggPose = EggPose(),
    contentDescription: String? = null,
) {
    AppImage(
        source = ImageSource.Asset("eggs/${sprite.file}.webp"),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier,
    ) { Canvas(Modifier.fillMaxSize()) { drawEggSprite(sprite, pose) } }
}
