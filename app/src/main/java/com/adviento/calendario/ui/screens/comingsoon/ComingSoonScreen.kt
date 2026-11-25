package com.adviento.calendario.ui.screens.comingsoon

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.theme.AdvientoTheme

@Composable
fun ComingSoonScreen(modifier: Modifier = Modifier) {
    MessagePanel(
        title = stringResource(R.string.coming_soon_title),
        body = stringResource(R.string.coming_soon_body),
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun ComingSoonPreview() {
    AdvientoTheme { ComingSoonScreen() }
}
