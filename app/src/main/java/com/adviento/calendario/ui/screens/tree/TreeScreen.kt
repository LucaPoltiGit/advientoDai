package com.adviento.calendario.ui.screens.tree

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.adviento.calendario.R
import com.adviento.calendario.domain.tree.TreeCatalog
import com.adviento.calendario.domain.tree.TreeGeometry
import com.adviento.calendario.model.GarlandWidth
import com.adviento.calendario.model.TreeItem
import com.adviento.calendario.model.TreePoint
import com.adviento.calendario.ui.components.MenuButton
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.screens.tree.components.NewKitDialog
import com.adviento.calendario.ui.screens.tree.components.StrokePreview
import com.adviento.calendario.ui.screens.tree.components.ToolPanelActions
import com.adviento.calendario.ui.screens.tree.components.ToolPanelState
import com.adviento.calendario.ui.screens.tree.components.TreeBackdrop
import com.adviento.calendario.ui.screens.tree.components.TreeCanvas
import com.adviento.calendario.ui.screens.tree.components.TreeToolPanel
import com.adviento.calendario.ui.components.tree.rememberOrnamentBitmaps
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing
import com.adviento.calendario.ui.theme.TreeColors

class TreeActions(
    val onOpenMenu: () -> Unit,
    val onToolSelected: (TreeTool) -> Unit,
    val onOrnamentSelected: (String) -> Unit,
    val onGarlandColorSelected: (Int) -> Unit,
    val onGarlandWidthSelected: (GarlandWidth) -> Unit,
    val onLightsColorSelected: (Int) -> Unit,
    val onPlaceOrnament: (TreePoint) -> Unit,
    val onMoveOrnament: (Long, TreePoint) -> Unit,
    val onStrokeFinished: (List<TreePoint>) -> Unit,
    val onEraseAt: (TreePoint) -> Unit,
    val onUndo: () -> Unit,
    val onLightsToggled: () -> Unit,
    val onNightToggled: () -> Unit,
    val onNewKitsSeen: () -> Unit,
)

@Composable
fun TreeScreen(uiState: TreeUiState, actions: TreeActions, modifier: Modifier = Modifier) {
    when (uiState) {
        TreeUiState.Loading -> Unit
        TreeUiState.StorageError -> MessagePanel(
            stringResource(R.string.storage_error_title),
            stringResource(R.string.storage_error_body),
            modifier,
        )
        is TreeUiState.Ready -> ReadyTree(uiState, actions, modifier)
    }
}

@Composable
private fun ReadyTree(state: TreeUiState.Ready, actions: TreeActions, modifier: Modifier) {
    val reducedMotion = rememberReducedMotion()
    val night by animateFloatAsState(
        targetValue = if (state.nightMode) 1f else 0f,
        animationSpec = tween(if (reducedMotion) 0 else NIGHT_FADE_MILLIS),
        label = "noche",
    )
    val ornamentIds = remember(state.kits) { state.kits.flatMapTo(HashSet()) { it.ornaments } }
    val bitmaps by rememberOrnamentBitmaps(ornamentIds)
    val lights = state.items.filterIsInstance<TreeItem.Lights>()
    val glow = remember(lights) { lights.flatMap { TreeColors.lights(it.colorDay) }.averageColor() }
    val ink = lerp(MaterialTheme.colorScheme.primary, TreeColors.nightInk, night)

    Column(modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val treeHeight = min(maxHeight - HEADER_HEIGHT - Spacing.xs, maxWidth / TreeGeometry.ASPECT)
            val floor = with(LocalDensity.current) { (treeHeight * FLOOR_RATIO).toPx() }
            TreeBackdrop(
                nightAmount = night,
                floorHeight = floor,
                glow = glow.takeIf { state.lightsOn },
                modifier = Modifier.fillMaxSize(),
            )
            TreeCanvas(
                items = state.items,
                bitmaps = bitmaps,
                tool = state.tool,
                strokePreview = when (state.tool) {
                    TreeTool.Garland -> state.garlandColorDay?.let { StrokePreview.Garland(TreeColors.garland(it), state.garlandWidth) }
                    TreeTool.Lights -> StrokePreview.Lights
                    else -> null
                },
                lightsOn = state.lightsOn,
                nightAmount = night,
                reducedMotion = reducedMotion,
                contentDescription = stringResource(R.string.tree_canvas_description),
                onTap = when (state.tool) {
                    TreeTool.Ornaments -> actions.onPlaceOrnament
                    TreeTool.Eraser -> actions.onEraseAt
                    else -> ({})
                },
                onMoveOrnament = actions.onMoveOrnament,
                onStrokeFinished = actions.onStrokeFinished,
                // Tamaño fijo: con solo la proporción, en vertical el lienzo se estiraba hasta arriba
                // y tapaba los botones del encabezado, que dejaban de responder.
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = Spacing.xs)
                    .size(width = treeHeight * TreeGeometry.ASPECT, height = treeHeight),
            )
            // Encima del lienzo, así sus botones siempre reciben los toques.
            TreeHeader(state, actions, ink, Modifier.align(Alignment.TopCenter))
            if (state.saveFailed) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.Center).padding(Spacing.lg),
                ) {
                    Text(
                        stringResource(R.string.tree_save_error),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(Spacing.md),
                    )
                }
            }
        }
        TreeToolPanel(
            state = ToolPanelState(
                tool = state.tool,
                hasKits = state.hasKits,
                tray = state.trayOrnaments,
                selectedOrnament = state.selectedOrnament,
                // El color más nuevo primero: es el que se acaba de estrenar.
                colorDays = state.kits.map { it.day }.asReversed(),
                garlandColorDay = state.garlandColorDay,
                garlandWidth = state.garlandWidth,
                lightsColorDay = state.lightsColorDay,
            ),
            bitmaps = bitmaps,
            actions = ToolPanelActions(
                onToolSelected = actions.onToolSelected,
                onOrnamentSelected = actions.onOrnamentSelected,
                onGarlandColorSelected = actions.onGarlandColorSelected,
                onGarlandWidthSelected = actions.onGarlandWidthSelected,
                onLightsColorSelected = actions.onLightsColorSelected,
            ),
        )
    }
    if (state.newKits.isNotEmpty()) {
        NewKitDialog(state.newKits, bitmaps, actions.onNewKitsSeen)
    }
}

@Composable
private fun TreeHeader(state: TreeUiState.Ready, actions: TreeActions, ink: Color, modifier: Modifier) {
    val toggleColors = IconButtonDefaults.iconToggleButtonColors(
        contentColor = ink,
        checkedContentColor = ink,
        checkedContainerColor = ink.copy(alpha = 0.14f),
    )
    Row(
        modifier.fillMaxWidth().padding(horizontal = Spacing.xs).padding(top = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
    ) {
        MenuButton(actions.onOpenMenu, tint = ink)
        Text(
            stringResource(R.string.tree_title),
            style = MaterialTheme.typography.headlineMedium,
            color = ink,
            modifier = Modifier.weight(1f),
        )
        IconToggleButton(checked = state.lightsOn, onCheckedChange = { actions.onLightsToggled() }, colors = toggleColors) {
            Icon(
                painterResource(if (state.lightsOn) R.drawable.ic_lights_on else R.drawable.ic_lights_off),
                contentDescription = stringResource(if (state.lightsOn) R.string.tree_lights_turn_off else R.string.tree_lights_turn_on),
            )
        }
        IconToggleButton(checked = state.nightMode, onCheckedChange = { actions.onNightToggled() }, colors = toggleColors) {
            Icon(
                painterResource(R.drawable.ic_night),
                contentDescription = stringResource(if (state.nightMode) R.string.tree_night_off else R.string.tree_night_on),
            )
        }
        IconButton(
            onClick = actions.onUndo,
            enabled = state.canUndo,
            colors = IconButtonDefaults.iconButtonColors(contentColor = ink, disabledContentColor = ink.copy(alpha = 0.35f)),
        ) {
            Icon(painterResource(R.drawable.ic_undo), contentDescription = stringResource(R.string.tree_undo))
        }
    }
}

/** Promedio de los colores de las luces, para teñir el cuarto a oscuras; `null` si no hay. */
private fun List<Color>.averageColor(): Color? = if (isEmpty()) {
    null
} else {
    Color(sumOf { it.red.toDouble() }.toFloat() / size, sumOf { it.green.toDouble() }.toFloat() / size, sumOf { it.blue.toDouble() }.toFloat() / size)
}

private val HEADER_HEIGHT = 56.dp
private const val FLOOR_RATIO = 0.075f
private const val NIGHT_FADE_MILLIS = 600

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun TreeScreenPreview() {
    val kits = TreeCatalog.kits.take(3)
    AdvientoTheme {
        TreeScreen(
            uiState = TreeUiState.Ready(
                items = listOf(
                    TreeItem.Garland(1, 8, GarlandWidth.Medium, listOf(TreePoint(0.3f, 0.45f), TreePoint(0.5f, 0.5f), TreePoint(0.72f, 0.44f))),
                    TreeItem.Lights(2, 9, listOf(TreePoint(0.22f, 0.66f), TreePoint(0.5f, 0.72f), TreePoint(0.8f, 0.64f))),
                ),
                kits = kits,
                trayOrnaments = kits.flatMap { it.ornaments },
                tool = TreeTool.Ornaments,
                selectedOrnament = "navidad_1",
                garlandColorDay = 8,
                garlandWidth = GarlandWidth.Medium,
                lightsColorDay = 9,
                lightsOn = true,
                nightMode = false,
                canUndo = true,
                newKits = emptyList(),
                saveFailed = false,
            ),
            actions = TreeActions({}, {}, {}, {}, {}, {}, {}, { _, _ -> }, {}, {}, {}, {}, {}, {}),
        )
    }
}
