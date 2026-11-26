package com.adviento.calendario.ui.eastereggs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.eggs.BlackCatEgg
import com.adviento.calendario.ui.eastereggs.eggs.PigeonEgg
import com.adviento.calendario.ui.eastereggs.eggs.RomaEgg
import com.adviento.calendario.ui.eastereggs.eggs.UiiaiEgg
import com.adviento.calendario.ui.eastereggs.eggs.WireEgg
import com.adviento.calendario.ui.theme.EggPalette

/**
 * Escenario al pie del calendario con el easter egg de la sesión. El destello del cable lo dibuja
 * quien lo contiene con [WhiteFlash], para que cubra toda la pantalla.
 */
@Composable
fun EasterEggStage(
    egg: EasterEggId?,
    onFound: (EasterEggId) -> Unit,
    onSound: (SoundEffect) -> Unit,
    onPartyChange: (Boolean) -> Unit,
    onFlash: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (egg == null || egg == EasterEggId.ImpatientDoor) return
    Box(modifier.fillMaxWidth().height(STAGE_HEIGHT)) {
        val edge = Modifier.padding(bottom = 8.dp)
        when (egg) {
            EasterEggId.BlackCat -> BlackCatEgg(
                onFound = { onFound(egg) },
                modifier = Modifier.align(Alignment.CenterEnd),
            )
            EasterEggId.Pigeon -> PigeonEgg(
                onFound = { onFound(egg) },
                modifier = edge.align(Alignment.BottomStart),
            )
            EasterEggId.Wire -> WireEgg(
                onZap = {
                    onFlash()
                    onSound(SoundEffect.Zap)
                    onFound(egg)
                },
                modifier = edge.align(Alignment.BottomStart),
            )
            EasterEggId.Roma -> RomaEgg(
                onEat = { onSound(SoundEffect.Munch) },
                onFound = { onFound(egg) },
                modifier = edge.align(Alignment.BottomEnd),
            )
            EasterEggId.Uiiai -> UiiaiEgg(
                onPartyStart = {
                    onPartyChange(true)
                    onSound(SoundEffect.UiiaiMusic)
                    onFound(egg)
                },
                onPartyEnd = { onPartyChange(false) },
                modifier = edge.align(Alignment.BottomEnd),
            )
            EasterEggId.ImpatientDoor -> Unit
        }
    }
}

private val STAGE_HEIGHT = 136.dp

/** Destello blanco breve; con animaciones reducidas es más suave. */
@Composable
fun WhiteFlash(key: Int, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(key) {
        alpha.snapTo(if (reduced) 0.35f else 0.85f)
        alpha.animateTo(0f, tween(if (reduced) 200 else 380))
    }
    Canvas(modifier.fillMaxSize()) { drawRect(EggPalette.flash.copy(alpha = alpha.value)) }
}
