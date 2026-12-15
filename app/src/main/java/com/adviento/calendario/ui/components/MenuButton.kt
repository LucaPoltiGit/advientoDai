package com.adviento.calendario.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.theme.AdvientoTheme

/** Botón hamburguesa: abre el menú lateral. */
@Composable
fun MenuButton(onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = MaterialTheme.colorScheme.primary) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(painterResource(R.drawable.ic_menu), contentDescription = stringResource(R.string.menu_open), tint = tint)
    }
}

@Preview(showBackground = true)
@Composable
private fun MenuButtonPreview() {
    AdvientoTheme { MenuButton(onClick = {}) }
}
