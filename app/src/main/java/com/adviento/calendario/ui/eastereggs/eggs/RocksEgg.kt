package com.adviento.calendario.ui.eastereggs.eggs

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.art.EggPose
import com.adviento.calendario.ui.eastereggs.art.drawRockShards
import com.adviento.calendario.ui.eastereggs.eggClickable
import com.adviento.calendario.ui.eastereggs.rememberEggClips
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.launch

private enum class RockState { Whole, Cracking, Shattering, Gone }

/** Una piedra chiquita y una grandota. Cada una se parte al tocarla y hace "faaa" (aguda la chica). */
@Composable
fun RocksEgg(playClip: ClipPlayer, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val clips = rememberEggClips(playClip)
    val scope = rememberCoroutineScope()
    val breakWith = { clip: EggClip ->
        onFound()
        scope.launch { clips.play(clip) }
        Unit
    }
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(28.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        BreakableRock(R.string.egg_rock_small, 58.dp, onBreak = { breakWith(EggClip.FaaaHigh) })
        BreakableRock(R.string.egg_rock_big, 116.dp, onBreak = { breakWith(EggClip.Faaa) })
    }
}

@Composable
private fun BreakableRock(@StringRes name: Int, width: Dp, onBreak: () -> Unit) {
    val reduced = rememberReducedMotion()
    val scope = rememberCoroutineScope()
    var state by rememberSaveable { mutableStateOf(RockState.Whole) }
    val crack = remember { Animatable(0f) }
    val shards = remember { Animatable(0f) }
    Box(Modifier.size(width = width, height = width * 0.8f)) {
        when (state) {
            RockState.Whole, RockState.Cracking -> EggSpriteImage(
                sprite = EggSprite.Rock,
                pose = EggPose(drop = crack.value),
                contentDescription = stringResource(name),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = sin(crack.value * PI.toFloat() * 8f) * 3.dp.toPx() * (1f - crack.value)
                    }
                    .eggClickable(stringResource(R.string.egg_touch)) {
                        if (state != RockState.Whole) return@eggClickable
                        state = RockState.Cracking
                        onBreak()
                        scope.launch {
                            crack.animateTo(1f, tween(if (reduced) 1 else 220, easing = LinearEasing))
                            state = RockState.Shattering
                            shards.animateTo(1f, tween(if (reduced) 1 else 700, easing = FastOutSlowInEasing))
                            state = RockState.Gone
                        }
                    },
            )
            RockState.Shattering -> Canvas(Modifier.fillMaxSize()) { drawRockShards(shards.value) }
            RockState.Gone -> Unit
        }
    }
}
