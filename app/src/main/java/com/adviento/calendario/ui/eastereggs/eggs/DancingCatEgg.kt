package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.eastereggs.EggSprite
import com.adviento.calendario.ui.eastereggs.EggSpriteImage
import com.adviento.calendario.ui.eastereggs.anim.EggAnimations
import com.adviento.calendario.ui.eastereggs.anim.EggGif
import com.adviento.calendario.ui.eastereggs.eggClickable
import kotlinx.coroutines.delay

private val CAT_HEIGHT = 128.dp
private val CAT_WIDTH = 118.dp

/** El GIF dura 5 s: baila dos vueltas y vuelve a sentarse. */
private const val DANCE_MILLIS = 10_000L

/** Un gato blanco sentado (`gato_blanco.webp`); al tocarlo se cambia por el que baila (`gato_baile.gif`). */
@Composable
fun DancingCatEgg(onFound: () -> Unit, modifier: Modifier = Modifier) {
    var dancing by remember { mutableStateOf(false) }
    val label = stringResource(R.string.egg_dancing_cat_name)
    LaunchedEffect(dancing) {
        if (!dancing) return@LaunchedEffect
        delay(DANCE_MILLIS)
        dancing = false
    }
    Box(
        modifier
            .size(width = CAT_WIDTH, height = CAT_HEIGHT)
            .eggClickable(label) {
                if (dancing) return@eggClickable
                dancing = true
                onFound()
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (dancing) {
            EggGif(
                asset = EggAnimations.DANCING_CAT_GIF,
                playing = true,
                contentDescription = label,
                modifier = Modifier.matchParentSize(),
                fallback = { EggSpriteImage(EggSprite.WhiteCat, Modifier.matchParentSize()) },
            )
        } else {
            EggSpriteImage(EggSprite.WhiteCat, Modifier.matchParentSize(), contentDescription = label)
        }
    }
}
