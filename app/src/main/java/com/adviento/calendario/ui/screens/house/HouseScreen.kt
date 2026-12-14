package com.adviento.calendario.ui.screens.house

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.ui.screens.house.components.FloorPicker
import com.adviento.calendario.ui.screens.house.components.FurnitureBox
import com.adviento.calendario.domain.house.Cell
import com.adviento.calendario.model.house.Resident
import com.adviento.calendario.ui.components.game16.rememberCharacterArt
import com.adviento.calendario.ui.screens.house.components.ResidentBar
import com.adviento.calendario.ui.screens.house.components.RoomCanvas
import com.adviento.calendario.ui.screens.house.components.RoomResidents
import com.adviento.calendario.ui.screens.house.components.character
import com.adviento.calendario.ui.screens.house.components.residentPoses
import com.adviento.calendario.ui.screens.house.components.RoomGeometry
import com.adviento.calendario.ui.screens.house.components.RoomTabs
import com.adviento.calendario.ui.screens.house.components.SelectionBar
import com.adviento.calendario.ui.screens.house.components.label
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.HouseColors
import com.adviento.calendario.ui.theme.Spacing
import kotlinx.coroutines.delay
import com.adviento.calendario.ui.components.game16.rememberHouseArt
import com.adviento.calendario.ui.components.game16.FurnitureView

private const val NOTICE_MILLIS = 2_800L

data class HouseActions(
    val onBack: () -> Unit = {},
    /** El ambiente y la columna que se ve en su medio (ahí aparecen los habitantes). */
    val onRoomSelected: (RoomId, Int?) -> Unit = { _, _ -> },
    val onPanelSelected: (HousePanel) -> Unit = {},
    /** El mueble y la columna que se ve en el medio (se pone lo más cerca posible de ella). */
    val onAddFurniture: (FurnitureKind, Int?) -> Unit = { _, _ -> },
    val onSelect: (Long?) -> Unit = {},
    val onMove: (Long, Int, Int) -> Unit = { _, _, _ -> },
    val onRotate: () -> Unit = {},
    val onStore: () -> Unit = {},
    val onFloorSelected: (FloorStyle) -> Unit = {},
    val onNoticeShown: () -> Unit = {},
    val onFrame: (Float) -> Unit = {},
    val onResidentTap: (Resident) -> Unit = {},
    val onResidentDone: () -> Unit = {},
    val onResidentWalk: (Cell) -> Unit = {},
    val onResidentUse: (Long) -> Unit = {},
)

/** Decorar la casa: el ambiente a la izquierda y la caja de muebles o los pisos a la derecha. */
@Composable
fun HouseScreen(
    uiState: HouseUiState,
    actions: HouseActions,
    modifier: Modifier = Modifier,
    residents: ResidentsUiState = ResidentsUiState(),
) {
    val placements = uiState.placements
    // Solo se cargan las vistas que se ven: las de los muebles puestos y el frente de los de la caja.
    val views = remember(placements, uiState.box) {
        (placements.map { FurnitureView(it.kind, it.facing) } + uiState.box.map { FurnitureView(it, Facing.Front) }).toSet()
    }
    val art = rememberHouseArt(views)
    // Cuánto está corrido cada ambiente y el tamaño del lienzo: con eso se sabe qué columna se ve.
    val scrolls = remember { mutableStateMapOf<RoomId, Float>() }
    var canvasSize by remember { mutableStateOf(Size.Zero) }
    var panelOpen by rememberSaveable { mutableStateOf(true) }
    fun centerColumn(room: RoomId = uiState.room) =
        if (canvasSize == Size.Zero) null else RoomGeometry(canvasSize, room, scrolls[room] ?: 0f).centerColumn()
    val characterArt = rememberCharacterArt(Resident.entries.map { it.character }, residentPoses)
    val onFrame by rememberUpdatedState(actions.onFrame)
    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                onFrame((now - last) / 1_000_000_000f)
                last = now
            }
        }
    }

    Row(modifier.fillMaxSize().background(HouseColors.backdrop)) {
        Column(Modifier.weight(1f).fillMaxHeight()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                TextButton(onClick = actions.onBack) { Text(stringResource(R.string.house_back)) }
                RoomTabs(uiState.room, { actions.onRoomSelected(it, centerColumn(it)) }, Modifier.weight(1f))
                if (!panelOpen) {
                    TextButton(onClick = { panelOpen = true }) { Text(stringResource(R.string.house_panel_show)) }
                }
            }
            Box(Modifier.weight(1f)) {
                if (!uiState.loading) {
                    RoomCanvas(
                        room = uiState.room,
                        floor = uiState.floor,
                        placements = placements,
                        selectedId = uiState.selectedId,
                        art = art,
                        scroll = scrolls[uiState.room] ?: 0f,
                        fits = uiState::fits,
                        onSelect = actions.onSelect,
                        onMove = actions.onMove,
                        onScroll = { scrolls[uiState.room] = it },
                        contentDescription = stringResource(uiState.room.label),
                        residents = RoomResidents(
                            residents = residents.residents,
                            selected = residents.selected,
                            art = characterArt,
                            onTap = actions.onResidentTap,
                            onWalk = actions.onResidentWalk,
                            onUse = actions.onResidentUse,
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = Spacing.sm)
                            .onSizeChanged { canvasSize = it.toSize() },
                    )
                }
                residents.selected?.let { resident ->
                    ResidentBar(
                        resident = resident,
                        onDone = actions.onResidentDone,
                        modifier = Modifier.align(Alignment.TopCenter).padding(Spacing.sm),
                    )
                }
                uiState.selected?.let { item ->
                    SelectionBar(
                        kind = item.kind,
                        onRotate = actions.onRotate,
                        onStore = actions.onStore,
                        onDone = { actions.onSelect(null) },
                        modifier = Modifier.align(Alignment.TopCenter).padding(Spacing.sm),
                    )
                }
                uiState.notice?.let { notice ->
                    LaunchedEffect(notice) {
                        delay(NOTICE_MILLIS)
                        actions.onNoticeShown()
                    }
                    Surface(
                        Modifier.align(Alignment.BottomCenter).padding(Spacing.sm),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.inverseSurface,
                    ) {
                        Text(
                            stringResource(notice),
                            Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
        if (panelOpen) {
            Surface(Modifier.width(PANEL_WIDTH).fillMaxHeight(), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.padding(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
                        PanelChip(HousePanel.Furniture, R.string.house_panel_furniture, uiState.panel, actions.onPanelSelected)
                        PanelChip(HousePanel.Floor, R.string.house_panel_floor, uiState.panel, actions.onPanelSelected)
                        TextButton(onClick = { panelOpen = false }) { Text(stringResource(R.string.house_panel_hide)) }
                    }
                    when (uiState.panel) {
                        HousePanel.Furniture -> FurnitureBox(
                            box = uiState.box,
                            image = { art.furniture(it, Facing.Front) },
                            onAdd = { actions.onAddFurniture(it, centerColumn()) },
                            hasFurniture = uiState.hasFurniture,
                        )
                        HousePanel.Floor -> FloorPicker(uiState.floor, art::floor, actions.onFloorSelected)
                    }
                }
            }
        }
    }
}

private val PANEL_WIDTH = 280.dp

@Composable
private fun PanelChip(panel: HousePanel, text: Int, current: HousePanel, onSelect: (HousePanel) -> Unit) {
    FilterChip(selected = panel == current, onClick = { onSelect(panel) }, label = { Text(stringResource(text)) })
}

@Preview(widthDp = 800, heightDp = 380)
@Composable
private fun HouseScreenPreview() {
    AdvientoTheme { HouseScreen(HouseUiState(loading = false, box = FurnitureKind.entries), HouseActions()) }
}
