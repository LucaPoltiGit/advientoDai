package com.adviento.calendario.ui.screens.tree.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.garlandColorName
import com.adviento.calendario.ui.components.lightsColorName
import com.adviento.calendario.ui.components.ornamentDescription
import com.adviento.calendario.ui.components.packNameRes
import com.adviento.calendario.domain.tree.TreeKit
import com.adviento.calendario.ui.theme.Spacing

/** Cartel de paquetes nuevos: las bolitas de cada uno y los colores que estrena el último. */
@Composable
fun NewKitDialog(kits: List<TreeKit>, bitmaps: Map<String, ImageBitmap>, onDismiss: () -> Unit) {
    val latest = kits.lastOrNull() ?: return
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest) {
            Column(
                Modifier.padding(Spacing.lg).heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Text(
                    pluralStringResource(R.plurals.tree_new_kit_title, kits.size, kits.size),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                kits.forEach { kit ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(packNameRes(kit.pack)), style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            kit.ornaments.forEach { id ->
                                bitmaps[id]?.let { Image(it, contentDescription = ornamentDescription(id), modifier = Modifier.size(48.dp)) }
                            }
                        }
                    }
                }
                Text(
                    stringResource(R.string.tree_new_kit_extras, garlandColorName(latest.day), lightsColorName(latest.day)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.touchTarget)) {
                    Text(stringResource(R.string.tree_new_kit_button))
                }
            }
        }
    }
}
