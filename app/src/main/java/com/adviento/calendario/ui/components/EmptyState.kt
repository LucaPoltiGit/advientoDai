package com.adviento.calendario.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.ui.theme.AdvientoTheme

@Composable
fun EmptyState(message: String, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
    AdvientoTheme { EmptyState("Todavía no hay nada acá.") }
}
