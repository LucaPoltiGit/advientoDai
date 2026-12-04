package com.adviento.calendario.ui.screens.tree.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.garlandColorName
import com.adviento.calendario.ui.components.lightsColorName
import com.adviento.calendario.ui.components.ornamentDescription
import com.adviento.calendario.model.GarlandWidth
import com.adviento.calendario.ui.screens.tree.TreeTool
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing
import com.adviento.calendario.ui.theme.TreeColors

/** Lo que muestra la caja de adornos; todo viene del estado de la pantalla. */
data class ToolPanelState(
    val tool: TreeTool,
    val hasKits: Boolean,
    val tray: List<String>,
    val selectedOrnament: String?,
    val colorDays: List<Int>,
    val garlandColorDay: Int?,
    val garlandWidth: GarlandWidth,
    val lightsColorDay: Int?,
)

class ToolPanelActions(
    val onToolSelected: (TreeTool) -> Unit,
    val onOrnamentSelected: (String) -> Unit,
    val onGarlandColorSelected: (Int) -> Unit,
    val onGarlandWidthSelected: (GarlandWidth) -> Unit,
    val onLightsColorSelected: (Int) -> Unit,
)

/** Caja de adornos: pestañas de herramienta arriba y, abajo, lo que se puede elegir con cada una. */
@Composable
fun TreeToolPanel(
    state: ToolPanelState,
    bitmaps: Map<String, ImageBitmap>,
    actions: ToolPanelActions,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(top = Spacing.sm, bottom = Spacing.sm)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.sm), horizontalArrangement = Arrangement.SpaceEvenly) {
                ToolTab(TreeTool.Ornaments, R.drawable.ic_tree_ornament, R.string.tree_tool_ornaments, state.tool, actions.onToolSelected)
                ToolTab(TreeTool.Garland, R.drawable.ic_tree_garland, R.string.tree_tool_garland, state.tool, actions.onToolSelected)
                ToolTab(TreeTool.Lights, R.drawable.ic_tree_lights, R.string.tree_tool_lights, state.tool, actions.onToolSelected)
                ToolTab(TreeTool.Eraser, R.drawable.ic_tree_eraser, R.string.tree_tool_eraser, state.tool, actions.onToolSelected)
            }
            Box(Modifier.fillMaxWidth().height(TRAY_HEIGHT), contentAlignment = Alignment.Center) {
                when {
                    !state.hasKits -> PanelHint(stringResource(R.string.tree_no_kits))
                    state.tool == TreeTool.Ornaments -> OrnamentTray(state, bitmaps, actions.onOrnamentSelected)
                    state.tool == TreeTool.Garland -> GarlandOptions(state, actions)
                    state.tool == TreeTool.Lights -> ColorRow(
                        days = state.colorDays,
                        selected = state.lightsColorDay,
                        colors = TreeColors::lights,
                        description = { stringResource(R.string.tree_lights_color_description, lightsColorName(it)) },
                        onSelect = actions.onLightsColorSelected,
                        footer = stringResource(R.string.tree_lights_hint),
                    )
                    else -> PanelHint(stringResource(R.string.tree_eraser_hint))
                }
            }
        }
    }
}

@Composable
private fun ToolTab(tool: TreeTool, @DrawableRes icon: Int, @StringRes label: Int, current: TreeTool, onSelect: (TreeTool) -> Unit) {
    val selected = tool == current
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .selectable(selected, role = Role.Tab) { onSelect(tool) }
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .padding(horizontal = Spacing.md, vertical = Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = color)
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Composable
private fun OrnamentTray(state: ToolPanelState, bitmaps: Map<String, ImageBitmap>, onSelect: (String) -> Unit) {
    if (state.tray.isEmpty()) {
        PanelHint(stringResource(R.string.tree_all_placed))
        return
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            items(state.tray, key = { it }) { id ->
                val selected = id == state.selectedOrnament
                val description = ornamentDescription(id)
                Box(
                    Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .selectable(selected, role = Role.RadioButton) { onSelect(id) }
                        .then(if (selected) Modifier.background(TreeColors.star.copy(alpha = 0.28f)) else Modifier)
                        .semantics { contentDescription = description },
                    contentAlignment = Alignment.Center,
                ) {
                    bitmaps[id]?.let { Image(it, contentDescription = null, modifier = Modifier.size(50.dp)) }
                }
            }
        }
        Text(
            stringResource(R.string.tree_ornaments_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Spacing.xs, start = Spacing.md, end = Spacing.md),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun GarlandOptions(state: ToolPanelState, actions: ToolPanelActions) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            GarlandWidth.entries.forEach { width ->
                WidthChip(width, selected = width == state.garlandWidth) { actions.onGarlandWidthSelected(width) }
            }
        }
        ColorRow(
            days = state.colorDays,
            selected = state.garlandColorDay,
            colors = TreeColors::garland,
            description = { stringResource(R.string.tree_garland_color_description, garlandColorName(it)) },
            onSelect = actions.onGarlandColorSelected,
            footer = null,
        )
    }
}

@Composable
private fun WidthChip(width: GarlandWidth, selected: Boolean, onClick: () -> Unit) {
    val label = stringResource(
        when (width) {
            GarlandWidth.Thin -> R.string.tree_width_thin
            GarlandWidth.Medium -> R.string.tree_width_medium
            GarlandWidth.Thick -> R.string.tree_width_thick
        },
    )
    val ink = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        val stroke = when (width) {
            GarlandWidth.Thin -> 2.dp
            GarlandWidth.Medium -> 4.dp
            GarlandWidth.Thick -> 7.dp
        }
        Canvas(Modifier.width(18.dp).height(12.dp)) {
            drawLine(ink, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), stroke.toPx(), StrokeCap.Round)
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = ink)
    }
}

@Composable
private fun ColorRow(
    days: List<Int>,
    selected: Int?,
    colors: (Int) -> List<Color>,
    description: @Composable (Int) -> String,
    onSelect: (Int) -> Unit,
    footer: String?,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        LazyRow(contentPadding = PaddingValues(horizontal = Spacing.md)) {
            items(days, key = { it }) { day ->
                val isSelected = day == selected
                val label = description(day)
                val swatch = colors(day)
                Box(
                    Modifier
                        .size(Spacing.touchTarget)
                        .clip(CircleShape)
                        .selectable(isSelected, role = Role.RadioButton) { onSelect(day) }
                        .semantics { contentDescription = label },
                    contentAlignment = Alignment.Center,
                ) {
                    val brush = if (swatch.size > 1) Brush.sweepGradient(swatch + swatch.first()) else Brush.linearGradient(swatch + swatch)
                    Box(
                        Modifier
                            .size(if (isSelected) 36.dp else 30.dp)
                            .border(if (isSelected) 3.dp else 1.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .padding(if (isSelected) 5.dp else 2.dp)
                            .clip(CircleShape)
                            .background(brush),
                    )
                }
            }
        }
        footer?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PanelHint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = Spacing.lg),
    )
}

private val TRAY_HEIGHT = 104.dp

@Preview(showBackground = true)
@Composable
private fun TreeToolPanelPreview() {
    AdvientoTheme {
        TreeToolPanel(
            state = ToolPanelState(TreeTool.Garland, true, emptyList(), null, listOf(8, 9, 10, 24), 9, GarlandWidth.Medium, 8),
            bitmaps = emptyMap(),
            actions = ToolPanelActions({}, {}, {}, {}, {}),
        )
    }
}
