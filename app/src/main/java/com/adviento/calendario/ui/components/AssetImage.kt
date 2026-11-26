package com.adviento.calendario.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage

/** Imagen de `assets/` o de una URI de contenido; mientras carga o si falta, muestra [placeholder]. */
@Composable
fun AppImage(
    source: ImageSource,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholder: @Composable () -> Unit,
) {
    SubcomposeAsyncImage(
        model = source.model,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
        loading = { placeholder() },
        error = { placeholder() },
    )
}

sealed interface ImageSource {
    val model: String

    data class Asset(val path: String) : ImageSource {
        override val model: String get() = "file:///android_asset/$path"
    }

    data class Content(val uri: String) : ImageSource {
        override val model: String get() = uri
    }
}
