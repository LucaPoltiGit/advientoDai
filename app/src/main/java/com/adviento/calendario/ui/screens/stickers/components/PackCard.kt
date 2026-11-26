package com.adviento.calendario.ui.screens.stickers.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.stickers.StickerProblem
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.screens.stickers.PackStatus
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing

private const val BYTES_PER_KB = 1024

@Composable
fun PackCard(pack: PackStatus, whatsAppInstalled: Boolean, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        Text(
            stringResource(R.string.stickers_pack_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(pack.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Text(pluralStringResource(R.plurals.stickers_count, pack.count, pack.count))
        if (pack.missingForMinimum > 0) {
            Text(
                pluralStringResource(R.plurals.stickers_missing, pack.missingForMinimum, pack.missingForMinimum),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (pack.problems.isNotEmpty()) {
            Text(
                stringResource(R.string.stickers_problems_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error,
            )
            pack.problems.forEach {
                Text(problemText(it), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
        if (!whatsAppInstalled) {
            Text(stringResource(R.string.stickers_whatsapp_missing), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Button(
            onClick = onAdd,
            enabled = pack.isReady && whatsAppInstalled,
            shape = ButtonShape,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Spacing.touchTarget),
        ) { Text(stringResource(R.string.stickers_add)) }
    }
}

@Composable
private fun problemText(problem: StickerProblem): String = when (problem) {
    is StickerProblem.Missing -> stringResource(R.string.sticker_problem_missing, problem.path)
    is StickerProblem.WrongFormat -> stringResource(R.string.sticker_problem_format, problem.path, problem.expected)
    is StickerProblem.WrongSize -> stringResource(
        R.string.sticker_problem_size,
        problem.path,
        problem.width,
        problem.height,
        problem.expected,
    )
    is StickerProblem.TooHeavy -> stringResource(
        R.string.sticker_problem_weight,
        problem.path,
        problem.bytes / BYTES_PER_KB,
        problem.maxBytes / BYTES_PER_KB,
    )
    is StickerProblem.WrongEmojiCount -> stringResource(R.string.sticker_problem_emojis, problem.path, problem.count)
}

@Preview(showBackground = true)
@Composable
private fun PackCardPreview() {
    AdvientoTheme {
        PackCard(
            PackStatus("a", "Adviento", 2, 1, listOf(StickerProblem.TooHeavy("stickers/dia_01_1.webp", 140_000, 102_400))),
            whatsAppInstalled = true,
            onAdd = {},
        )
    }
}
