package com.adviento.calendario.ui.eastereggs

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.adviento.calendario.ui.eastereggs.art.Almendra
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.art.GrayCat
import com.adviento.calendario.ui.eastereggs.art.Pistacho
import com.adviento.calendario.ui.eastereggs.art.drawAlexa
import com.adviento.calendario.ui.eastereggs.art.drawApple
import com.adviento.calendario.ui.eastereggs.art.drawSoap
import com.adviento.calendario.ui.eastereggs.art.drawBowl
import com.adviento.calendario.ui.eastereggs.art.drawCane
import com.adviento.calendario.ui.eastereggs.art.drawCockroach
import com.adviento.calendario.ui.eastereggs.art.drawGranny
import com.adviento.calendario.ui.eastereggs.art.drawHay
import com.adviento.calendario.ui.eastereggs.art.drawPeekingCat
import com.adviento.calendario.ui.eastereggs.art.drawPigeon
import com.adviento.calendario.ui.eastereggs.art.drawRoma
import com.adviento.calendario.ui.eastereggs.art.drawSideCat
import com.adviento.calendario.ui.eastereggs.art.drawUiiaiCat
import com.adviento.calendario.ui.eastereggs.art.drawWire
import com.adviento.calendario.ui.eastereggs.art.drawFly
import com.adviento.calendario.ui.eastereggs.art.drawOrange
import com.adviento.calendario.ui.eastereggs.art.drawOwl
import com.adviento.calendario.ui.eastereggs.art.drawRock

/** Dibujo de reemplazo de cada personaje, usado cuando no hay imagen propia en `assets/eggs/`. */
fun DrawScope.drawEggSprite(sprite: EggSprite, pose: EggPose) = when (sprite) {
    EggSprite.PistachoPeeking -> drawPeekingCat(pose)
    EggSprite.PistachoWalking -> drawSideCat(Pistacho, pose)
    EggSprite.Almendra -> drawSideCat(Almendra, pose)
    EggSprite.GrayCat -> drawSideCat(GrayCat, pose)
    EggSprite.Uiiai -> drawUiiaiCat(pose)
    EggSprite.Pigeon -> drawPigeon(pose)
    EggSprite.Cockroach -> drawCockroach(pose)
    EggSprite.Wire -> drawWire(pose)
    EggSprite.Roma -> drawRoma(pose)
    EggSprite.Hay -> drawHay()
    EggSprite.Bowl -> drawBowl(pose)
    EggSprite.Granny -> drawGranny(pose)
    EggSprite.Cane -> drawCane()
    EggSprite.Alexa -> drawAlexa(pose)
    EggSprite.Rock -> drawRock(pose)
    EggSprite.ClapCat -> drawSideCat(Pistacho, pose)
    EggSprite.Owl -> drawOwl(pose)
    EggSprite.Orange -> drawOrange()
    EggSprite.Fly -> drawFly(pose)
    EggSprite.Cassie -> drawSideCat(Almendra, pose)
    EggSprite.Apple -> drawApple()
    EggSprite.Soap -> drawSoap()
    // Fotos e ilustraciones de la v2: sin dibujo de reemplazo.
    EggSprite.WhiteCat -> drawSideCat(GrayCat, pose)
    EggSprite.Mate, EggSprite.Speakers, EggSprite.PlatypusHat -> Unit
}
