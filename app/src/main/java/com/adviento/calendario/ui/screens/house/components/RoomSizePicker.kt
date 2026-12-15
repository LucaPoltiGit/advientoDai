package com.adviento.calendario.ui.screens.house.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.house.RoomSize
import com.adviento.calendario.ui.theme.AdvientoTheme

/** Ancho y fondo del ambiente, de a una celda, entre el mínimo y el máximo de [RoomSize]. */
@Composable
fun RoomSizePicker(size: RoomSize, onResize: (RoomSize) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Stepper(
            label = stringResource(R.string.house_size_width),
            value = size.columns,
            range = RoomSize.MIN_COLUMNS..RoomSize.MAX_COLUMNS,
            onChange = { onResize(size.copy(columns = it)) },
        )
        Stepper(
            label = stringResource(R.string.house_size_depth),
            value = size.rows,
            range = RoomSize.MIN_ROWS..RoomSize.MAX_ROWS,
            onChange = { onResize(size.copy(rows = it)) },
        )
    }
}

@Composable
private fun Stepper(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    val smaller = stringResource(R.string.house_size_smaller, label)
    val bigger = stringResource(R.string.house_size_bigger, label)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        FilledTonalIconButton(
            onClick = { onChange(value - 1) },
            enabled = value > range.first,
            modifier = Modifier.semantics { contentDescription = smaller },
        ) { Text(stringResource(R.string.house_size_minus), style = MaterialTheme.typography.titleMedium) }
        Text(
            value.toString(),
            Modifier.widthIn(min = 36.dp),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        FilledTonalIconButton(
            onClick = { onChange(value + 1) },
            enabled = value < range.last,
            modifier = Modifier.semantics { contentDescription = bigger },
        ) { Text(stringResource(R.string.house_size_plus), style = MaterialTheme.typography.titleMedium) }
    }
}

@Preview(widthDp = 260)
@Composable
private fun RoomSizePickerPreview() {
    AdvientoTheme { RoomSizePicker(RoomSize(14, 4), {}) }
}
