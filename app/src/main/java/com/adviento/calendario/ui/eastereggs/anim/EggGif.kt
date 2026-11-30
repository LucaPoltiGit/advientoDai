package com.adviento.calendario.ui.eastereggs.anim

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.SubcomposeAsyncImage
import coil.decode.BitmapFactoryDecoder
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.adviento.calendario.ui.components.rememberReducedMotion

/**
 * GIF o WebP animado de `assets/` ([asset]). Mientras no [playing] (o con animaciones reducidas)
 * muestra el primer cuadro quieto. Si falta el archivo se ve [fallback]. Antes de Android 9 un WebP
 * animado queda quieto. [onShown] avisa cuando ya está en pantalla (o falló), para sincronizar audio.
 */
@Composable
fun EggGif(
    asset: String,
    playing: Boolean,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    onShown: () -> Unit = {},
    fallback: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val animate = playing && !rememberReducedMotion()
    val request = remember(asset, animate) {
        ImageRequest.Builder(context)
            .data("file:///android_asset/$asset")
            .decoderFactory(
                when {
                    !animate -> BitmapFactoryDecoder.Factory()
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> ImageDecoderDecoder.Factory()
                    asset.endsWith(".gif") -> GifDecoder.Factory()
                    else -> BitmapFactoryDecoder.Factory()
                },
            )
            // El cuadro quieto y el animado no comparten caché.
            .memoryCacheKey("$asset#$animate")
            // Al pasar a animado, el cuadro quieto se ve mientras carga: sin parpadeo.
            .placeholderMemoryCacheKey("$asset#false")
            .build()
    }
    SubcomposeAsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier,
        error = { fallback() },
        onSuccess = { onShown() },
        onError = { onShown() },
    )
}
