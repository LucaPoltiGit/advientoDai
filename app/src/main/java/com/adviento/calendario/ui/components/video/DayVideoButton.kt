package com.adviento.calendario.ui.components.video

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.repository.VideoState
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing

/**
 * Botón "Ver video" del dibujo, con la descarga y los avisos si todavía no está o no hay conexión.
 * "Recargar video" lo vuelve a bajar del repo, por si se reemplazó, y lo reproduce.
 */
@Composable
fun DayVideoButton(state: VideoState?, onPlay: () -> Unit, onReload: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        when (state) {
            is VideoState.Downloading -> {
                Text(stringResource(R.string.video_downloading), style = MaterialTheme.typography.bodyMedium)
                val progress = state.progress
                if (progress == null) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                } else {
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
            }
            else -> {
                OutlinedButton(
                    onClick = onPlay,
                    shape = ButtonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Spacing.touchTarget),
                ) {
                    Icon(painterResource(R.drawable.ic_play), contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Spacing.sm))
                    Text(stringResource(R.string.video_play))
                }
                TextButton(
                    onClick = onReload,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .heightIn(min = Spacing.touchTarget),
                ) {
                    Icon(painterResource(R.drawable.ic_refresh), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(Spacing.xs))
                    Text(stringResource(R.string.video_reload))
                }
                val message = when (state) {
                    VideoState.NotYet -> R.string.video_not_yet
                    VideoState.Offline -> R.string.video_offline
                    VideoState.NotConfigured -> R.string.video_not_configured
                    else -> null
                }
                message?.let {
                    Text(
                        stringResource(it),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DayVideoButtonPreview() {
    AdvientoTheme {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            DayVideoButton(null, {}, {})
            DayVideoButton(VideoState.Downloading(0.4f), {}, {})
            DayVideoButton(VideoState.NotYet, {}, {})
        }
    }
}
