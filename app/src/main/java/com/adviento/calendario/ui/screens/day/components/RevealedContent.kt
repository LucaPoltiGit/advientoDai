package com.adviento.calendario.ui.screens.day.components

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.domain.repository.VideoState
import com.adviento.calendario.model.Drawing
import com.adviento.calendario.ui.components.AppImage
import com.adviento.calendario.ui.components.DrawingPlaceholder
import com.adviento.calendario.ui.components.ImageSource
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.components.video.DayVideoButton
import com.adviento.calendario.ui.theme.AdvientoTheme

/** El dibujo del día, una vez validado el código, con su video. Si falta la imagen, muestra su lugar. */
@Composable
fun RevealedContent(
    drawing: Drawing,
    video: VideoState?,
    onPlayVideo: () -> Unit,
    onReloadVideo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier) {
        Text(
            stringResource(R.string.label_drawing),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
        AppImage(
            source = ImageSource.Asset(drawing.asset),
            contentDescription = drawing.title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.medium),
        ) { DrawingPlaceholder(drawing.title, stringResource(R.string.drawing_placeholder)) }
        DayVideoButton(video, onPlayVideo, onReloadVideo)
    }
}

@Preview(showBackground = true)
@Composable
private fun RevealedContentPreview() {
    AdvientoTheme { RevealedContent(Drawing("", "Faro"), null, {}, {}) }
}
