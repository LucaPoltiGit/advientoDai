package com.adviento.calendario.ui.eastereggs.anim

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.LaunchedEffect
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

/**
 * Animación Lottie de `assets/`. Se reproduce una vez completa y después repite desde
 * [loopFromFrame] (o entera, si es `null`). Si el archivo falta o no se puede leer, se ve [fallback].
 * Con animaciones reducidas queda quieta en el último cuadro de la entrada.
 */
@Composable
fun LottieEggAnimation(
    asset: String,
    modifier: Modifier = Modifier,
    loopFromFrame: Int? = null,
    contentScale: ContentScale = ContentScale.FillWidth,
    alignment: Alignment = Alignment.BottomCenter,
    contentDescription: String? = null,
    fallback: @Composable () -> Unit = {},
) {
    val reduced = rememberReducedMotion()
    val result = rememberLottieComposition(LottieCompositionSpec.Asset(asset))
    val composition = result.value
    var introDone by remember(asset) { mutableStateOf(false) }
    val looping = introDone && loopFromFrame != null
    val clip = if (looping && composition != null) {
        LottieClipSpec.Frame(min = loopFromFrame, max = composition.endFrame.toInt())
    } else {
        null
    }
    val state = animateLottieCompositionAsState(
        composition = composition,
        isPlaying = !reduced,
        iterations = if (looping || loopFromFrame == null) LottieConstants.IterateForever else 1,
        clipSpec = clip,
    )
    LaunchedEffect(state.isAtEnd, composition) {
        if (composition != null && state.isAtEnd && !introDone) introDone = true
    }
    val semantics = if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier

    if (result.isFailure) {
        Box(modifier.then(semantics)) { fallback() }
        return
    }
    LottieAnimation(
        composition = composition,
        progress = { if (reduced) 1f else state.progress },
        contentScale = contentScale,
        alignment = alignment,
        modifier = modifier.then(semantics).clipToBounds(),
    )
}
