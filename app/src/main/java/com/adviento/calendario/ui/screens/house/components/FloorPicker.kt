package com.adviento.calendario.ui.screens.house.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

/** Muestras de piso: cada una es un pedacito de 2 x 2 celdas. */
@Composable
fun FloorPicker(
    current: FloorStyle,
    texture: (FloorStyle) -> ImageBitmap?,
    onSelect: (FloorStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            stringResource(R.string.house_floor_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            items(FloorStyle.entries, key = { it.name }) { style ->
                FloorSwatch(style, texture(style), selected = style == current, onClick = { onSelect(style) })
            }
        }
    }
}

@Composable
private fun FloorSwatch(style: FloorStyle, texture: ImageBitmap?, selected: Boolean, onClick: () -> Unit) {
    val outline = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Column(
        Modifier
            .semantics { this.selected = selected }
            .clickable(role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1.4f)
                .clip(MaterialTheme.shapes.small)
                .border(if (selected) 3.dp else 1.dp, outline, MaterialTheme.shapes.small),
        ) {
            val w = size.width / 2
            val h = size.height / 2
            for (y in 0..1) for (x in 0..1) drawFloorCell(Rect(x * w, y * h, (x + 1) * w, (y + 1) * h), style, texture, x, y)
        }
        Text(
            stringResource(style.label),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(widthDp = 260)
@Composable
private fun FloorPickerPreview() {
    AdvientoTheme { FloorPicker(FloorStyle.WoodDark, { null }, {}) }
}
