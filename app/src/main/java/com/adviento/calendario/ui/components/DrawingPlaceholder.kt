package com.adviento.calendario.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.AdvientoThemeExtras
import com.adviento.calendario.ui.theme.Spacing

/** Lugar del dibujo mientras el archivo no existe: papel de regalo con el título. */
@Composable
fun DrawingPlaceholder(title: String, hint: String?, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = AdvientoThemeExtras.doorColors.paper,
        contentColor = AdvientoThemeExtras.doorColors.onPaper,
    ) {
        Column(
            Modifier.padding(Spacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.xs, Alignment.CenterVertically),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            hint?.let { Text(it, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center) }
        }
    }
}

@Preview(showBackground = true, widthDp = 160, heightDp = 160)
@Composable
private fun DrawingPlaceholderPreview() {
    AdvientoTheme { DrawingPlaceholder("Faro", "Falta el archivo") }
}
