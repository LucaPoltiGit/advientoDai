package com.adviento.calendario.ui.screens.day.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.tree.TreeCatalog
import com.adviento.calendario.domain.tree.TreeKit
import com.adviento.calendario.ui.components.AppImage
import com.adviento.calendario.ui.components.ImageSource
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.components.garlandColorName
import com.adviento.calendario.ui.components.lightsColorName
import com.adviento.calendario.ui.components.ornamentDescription
import com.adviento.calendario.ui.components.packNameRes
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

/** Lo que trae la puerta para el arbolito: las 5 bolitas y los colores nuevos. */
@Composable
fun TreeKitCard(kit: TreeKit, onOpenTree: () -> Unit, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        Text(
            stringResource(R.string.day_tree_kit_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            kit.ornaments.forEach { id ->
                AppImage(
                    source = ImageSource.Asset(TreeCatalog.ornamentAsset(id)),
                    contentDescription = ornamentDescription(id),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(56.dp),
                ) { Box(Modifier.size(56.dp)) }
            }
        }
        Text(
            stringResource(
                R.string.day_tree_kit_body,
                stringResource(packNameRes(kit.pack)),
                garlandColorName(kit.day),
                lightsColorName(kit.day),
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
        OutlinedButton(
            onClick = onOpenTree,
            modifier = Modifier.align(Alignment.End).heightIn(min = Spacing.touchTarget),
        ) { Text(stringResource(R.string.tree_open)) }
    }
}

@Preview(showBackground = true)
@Composable
private fun TreeKitCardPreview() {
    AdvientoTheme { TreeCatalog.kit(9)?.let { TreeKitCard(it, onOpenTree = {}) } }
}
