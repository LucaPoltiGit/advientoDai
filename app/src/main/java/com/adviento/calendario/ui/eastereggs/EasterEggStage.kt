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
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.eggs.AlexaEgg
import com.adviento.calendario.ui.eastereggs.eggs.BurgerEgg
import com.adviento.calendario.ui.eastereggs.eggs.CapDuckEgg
import com.adviento.calendario.ui.eastereggs.eggs.CocoCatsEgg
import com.adviento.calendario.ui.eastereggs.eggs.LostRidersEgg
import com.adviento.calendario.ui.eastereggs.eggs.HeartbrokenEgg
import com.adviento.calendario.ui.eastereggs.eggs.GhostEgg
import com.adviento.calendario.ui.eastereggs.eggs.PumpkinCatsEgg
import com.adviento.calendario.ui.eastereggs.eggs.PlatypusEgg
import com.adviento.calendario.ui.eastereggs.eggs.CapybaraEgg
import com.adviento.calendario.ui.eastereggs.eggs.CassieEgg
import com.adviento.calendario.ui.eastereggs.eggs.DancingCatEgg
import com.adviento.calendario.ui.eastereggs.eggs.HeadphonesEgg
import com.adviento.calendario.ui.eastereggs.eggs.PianoEgg
import com.adviento.calendario.ui.eastereggs.eggs.RaccoonEgg
import com.adviento.calendario.ui.eastereggs.eggs.SheepEgg
import com.adviento.calendario.ui.eastereggs.eggs.SunflowerEgg
import com.adviento.calendario.ui.eastereggs.eggs.ClapCatEgg
import com.adviento.calendario.ui.eastereggs.eggs.CoffeeEgg
import com.adviento.calendario.ui.eastereggs.eggs.DuckEgg
import com.adviento.calendario.ui.eastereggs.eggs.MonkeyEgg
import com.adviento.calendario.ui.eastereggs.eggs.OrangeEgg
import com.adviento.calendario.ui.eastereggs.eggs.OwlEgg
import com.adviento.calendario.ui.eastereggs.eggs.RocksEgg
import com.adviento.calendario.ui.eastereggs.eggs.BlackCatEgg
import com.adviento.calendario.ui.eastereggs.eggs.CockroachEgg
import com.adviento.calendario.ui.eastereggs.eggs.GrannyEgg
import com.adviento.calendario.ui.eastereggs.eggs.PigeonEgg
import com.adviento.calendario.ui.eastereggs.eggs.RomaEgg
import com.adviento.calendario.ui.eastereggs.eggs.SadCatEgg
import com.adviento.calendario.ui.eastereggs.eggs.UiiaiEgg
import com.adviento.calendario.ui.eastereggs.eggs.WireEgg
import com.adviento.calendario.ui.theme.EggPalette

/** Lo que un easter egg puede pedirle a la pantalla que lo contiene. */
data class EggEffects(
    val playClip: ClipPlayer,
    val onSound: (SoundEffect) -> Unit,
    val onFlash: () -> Unit,
    val onRainChange: (Boolean) -> Unit,
    val onPartyStart: () -> Unit,
    /** Luces de boliche sobre toda la pantalla (parlante de Pedro). */
    val onDiscoChange: (Boolean) -> Unit = {},
    /** Papelitos de festejo sobre toda la pantalla (canción del piano terminada). */
    val onConfetti: () -> Unit = {},
    /** Luz tenue celeste y azul sobre toda la pantalla (coro de patos de Onini). */
    val onMoodLightChange: (Boolean) -> Unit = {},
)

/**
 * Escenario al pie del calendario con el easter egg de la sesión. Los efectos que ocupan toda la
 * pantalla (destello, lluvia, fiesta del uiiai) los dibuja quien lo contiene.
 */
@Composable
fun EasterEggStage(
    egg: EasterEggId?,
    partyActive: Boolean,
    uiiaiActivated: Boolean,
    onUiiaiActivated: () -> Unit,
    effects: EggEffects,
    onFound: (EasterEggId) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (egg == null || egg == EasterEggId.ImpatientDoor) return
    val found = { onFound(egg) }
    Box(modifier.fillMaxWidth().height(STAGE_HEIGHT)) {
        when (egg) {
            EasterEggId.BlackCat -> BlackCatEgg(found, Modifier.align(Alignment.CenterEnd))
            EasterEggId.Pigeon -> PigeonEgg(found, Modifier.align(Alignment.BottomStart))
            EasterEggId.Wire -> WireEgg(
                onZap = {
                    effects.onFlash()
                    effects.onSound(SoundEffect.Zap)
                    found()
                },
                modifier = Modifier.align(Alignment.BottomStart),
            )
            EasterEggId.Roma -> RomaEgg(
                onEat = { effects.onSound(SoundEffect.Munch) },
                onFound = found,
                modifier = Modifier.align(Alignment.BottomEnd),
            )
            EasterEggId.Uiiai -> if (!partyActive) {
                UiiaiEgg(
                    activated = uiiaiActivated,
                    onActivate = onUiiaiActivated,
                    onPartyStart = {
                        found()
                        effects.onPartyStart()
                    },
                    modifier = Modifier.align(Alignment.BottomEnd),
                )
            }
            EasterEggId.Granny -> GrannyEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Cockroach -> CockroachEgg(found, Modifier.align(Alignment.BottomStart))
            EasterEggId.SadCat -> SadCatEgg(effects.playClip, found, Modifier.align(Alignment.BottomStart))
            EasterEggId.Alexa -> AlexaEgg(effects.playClip, effects.onRainChange, found, Modifier.align(Alignment.BottomEnd))
            EasterEggId.Rocks -> RocksEgg(effects.playClip, found, Modifier.align(Alignment.BottomStart).padding(start = 8.dp))
            EasterEggId.ClapCat -> ClapCatEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Coffee -> CoffeeEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Burger -> BurgerEgg(effects.playClip, found, Modifier.align(Alignment.BottomStart))
            EasterEggId.Owl -> OwlEgg(effects.onSound, found, Modifier.align(Alignment.BottomEnd))
            EasterEggId.Orange -> OrangeEgg(effects.onSound, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Cassie -> CassieEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Headphones -> HeadphonesEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.DancingCat -> DancingCatEgg(found, Modifier.align(Alignment.BottomEnd).padding(end = 24.dp))
            EasterEggId.Capybara -> CapybaraEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Sheep -> SheepEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Raccoon -> RaccoonEgg(effects.playClip, effects.onDiscoChange, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Piano -> PianoEgg(effects.onSound, effects.onConfetti, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Sunflower -> SunflowerEgg(found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Monkey -> MonkeyEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Duck -> DuckEgg(effects.playClip, effects.onMoodLightChange, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.CapDuck -> CapDuckEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Heartbroken -> HeartbrokenEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Ghost -> GhostEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.PumpkinCats -> PumpkinCatsEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.Platypus -> PlatypusEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.CocoCats -> CocoCatsEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.LostRiders -> LostRidersEgg(effects.playClip, found, Modifier.align(Alignment.BottomCenter))
            EasterEggId.ImpatientDoor -> Unit
        }
    }
}

private val STAGE_HEIGHT = 156.dp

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
