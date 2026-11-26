package com.adviento.calendario.ui.screens.album.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.AppImage
import com.adviento.calendario.ui.components.DrawingPlaceholder
import com.adviento.calendario.ui.components.ImageSource
import com.adviento.calendario.ui.screens.album.AlbumDrawing
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun DrawingTile(drawing: AlbumDrawing, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            AppImage(
                source = ImageSource.Asset(drawing.asset),
                contentDescription = drawing.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(MaterialTheme.shapes.medium),
            ) { DrawingPlaceholder(drawing.title, hint = null) }
            Column(Modifier.padding(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                Text(
                    stringResource(R.string.tester_day_title, drawing.day),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(drawing.title, style = MaterialTheme.typography.titleMedium)
                val extras = listOfNotNull(
                    stringResource(R.string.album_has_note).takeIf { drawing.hasNote },
                    stringResource(R.string.album_has_photo).takeIf { drawing.hasPhoto },
                )
                if (extras.isNotEmpty()) {
                    Text(
                        extras.joinToString(stringResource(R.string.list_separator)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun DrawingTilePreview() {
    AdvientoTheme { DrawingTile(AlbumDrawing(3, "Nube", "", hasNote = true, hasPhoto = true), {}) }
}
