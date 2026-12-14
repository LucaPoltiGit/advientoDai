package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.theme.AdvientoTheme

/**
 * Abre el menú del juego del 16, cualquier nivel (con el de prueba) y la casa con todos los muebles;
 * también regala monedas para probar la máquina.
 */
@Composable
fun PlatformerTesterCard(
    onOpenGame: () -> Unit,
    onOpen: () -> Unit,
    onOpenHouse: () -> Unit,
    onGiftCoins: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier) {
        Text(
            stringResource(R.string.tester_platformer_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            stringResource(R.string.tester_platformer_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onOpenGame) { Text(stringResource(R.string.tester_game_open)) }
        OutlinedButton(onClick = onOpen) { Text(stringResource(R.string.tester_platformer_open)) }
        OutlinedButton(onClick = onOpenHouse) { Text(stringResource(R.string.tester_house_open)) }
        OutlinedButton(onClick = onGiftCoins) { Text(stringResource(R.string.tester_game_coins)) }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlatformerTesterCardPreview() {
    AdvientoTheme { PlatformerTesterCard({}, {}, {}, {}) }
}
