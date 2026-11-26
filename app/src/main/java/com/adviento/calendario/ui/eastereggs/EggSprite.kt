package com.adviento.calendario.ui.eastereggs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.adviento.calendario.ui.components.AppImage
import com.adviento.calendario.ui.components.ImageSource

/** Cada personaje se puede reemplazar dejando `assets/eggs/<archivo>.webp`. */
enum class EggSprite(val file: String) {
    BlackCat("gato_negro"),
    OrangeCat("gato_naranja"),
    Pigeon("palomita"),
    Wire("cable"),
    Roma("roma"),
    Hay("fardito"),
    Uiiai("gato_uiiai"),
}

@Composable
fun EggSpriteImage(
    sprite: EggSprite,
    modifier: Modifier = Modifier,
    frame: Float = 0f,
    contentDescription: String? = null,
) {
    AppImage(
        source = ImageSource.Asset("eggs/${sprite.file}.webp"),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier,
    ) { Canvas(Modifier.fillMaxSize()) { drawEggSprite(sprite, frame) } }
}
