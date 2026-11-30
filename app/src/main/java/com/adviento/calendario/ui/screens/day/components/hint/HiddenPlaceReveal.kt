package com.adviento.calendario.ui.screens.day.components.hint

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

/** El escondite del día, destacado, cuando se resolvió el ahorcado o el puzzle. */
@Composable
fun HiddenPlaceReveal(place: String, reducedMotion: Boolean, modifier: Modifier = Modifier) {
    val visible = remember { MutableTransitionState(reducedMotion) }
    visible.targetState = true
    AnimatedVisibility(visible, modifier, enter = fadeIn() + scaleIn(initialScale = INITIAL_SCALE)) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(stringResource(R.string.hint_place_label), style = MaterialTheme.typography.labelLarge)
                Text(place, style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.hint_place_go), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private const val INITIAL_SCALE = 0.85f

@Preview(showBackground = true)
@Composable
private fun HiddenPlaceRevealPreview() {
    AdvientoTheme { HiddenPlaceReveal("Atrás del pizarrón de corcho", reducedMotion = true) }
}
