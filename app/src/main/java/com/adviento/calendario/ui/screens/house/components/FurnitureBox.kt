package com.adviento.calendario.ui.screens.house.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing
import com.adviento.calendario.ui.components.game16.label

/** Los muebles que no están puestos: tocar uno lo pone en el ambiente que se ve. */
@Composable
fun FurnitureBox(
    box: List<FurnitureKind>,
    image: (FurnitureKind) -> ImageBitmap?,
    onAdd: (FurnitureKind) -> Unit,
    modifier: Modifier = Modifier,
    hasFurniture: Boolean = true,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Text(
            stringResource(
                when {
                    !hasFurniture -> R.string.house_box_none
                    box.isEmpty() -> R.string.house_box_empty
                    else -> R.string.house_box_hint
                },
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            items(box, key = { it.name }) { kind ->
                FurnitureTile(stringResource(kind.label), image(kind), onClick = { onAdd(kind) })
            }
        }
    }
}

@Composable
private fun FurnitureTile(name: String, image: ImageBitmap?, onClick: () -> Unit) {
    Column(
        Modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
            if (image != null) Image(image, contentDescription = null)
        }
        Text(
            name,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(widthDp = 260)
@Composable
private fun FurnitureBoxPreview() {
    AdvientoTheme { FurnitureBox(FurnitureKind.entries.take(5), { null }, {}) }
}
