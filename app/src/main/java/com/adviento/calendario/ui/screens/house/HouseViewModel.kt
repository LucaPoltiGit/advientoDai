package com.adviento.calendario.ui.screens.house

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.R
import com.adviento.calendario.domain.house.Cell
import com.adviento.calendario.domain.house.FurnitureUse
import com.adviento.calendario.domain.house.HouseResidents
import com.adviento.calendario.domain.game16.GameSound
import com.adviento.calendario.domain.game16.GameSounds
import com.adviento.calendario.domain.house.HouseRules
import com.adviento.calendario.domain.house.HouseSoundCues
import com.adviento.calendario.domain.repository.HouseRepository
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.HouseState
import com.adviento.calendario.model.house.Resident
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.model.house.RoomSize
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val DEFAULT_COLUMN = 4

/** Un cuadro muy largo (la app estuvo en pausa) no hace que salten de golpe. */
private const val MAX_FRAME_SECONDS = 0.1f

/**
 * Decorar la casa con lo que hay en [owned] (cuántos de cada uno): lo viejo, lo de la máquina de monedas y lo de
 * los niveles (o todo, desde el Tester).
 */
class HouseViewModel(
    private val repository: HouseRepository,
    private val owned: Flow<Map<FurnitureKind, Int>> = flowOf(FurnitureKind.entries.associateWith { it.copies }),
    private val sounds: GameSounds = GameSounds.Silent,
) : ViewModel() {

    private data class Local(
        val room: RoomId = RoomId.Bedroom,
        val selectedId: Long? = null,
        val panel: HousePanel = HousePanel.Furniture,
        @StringRes val notice: Int? = null,
        val using: FurnitureInUse? = null,
    )

    private val local = MutableStateFlow(Local())

    private val sim = HouseResidents()
    private var house: HouseState? = null

    /** Los muebles que tienen animación de uso. */
    private var animated: Set<FurnitureKind> = emptySet()
    private val _residents = MutableStateFlow(ResidentsUiState())

    /** Dai, Pistacho y Almendra: cambia en cada cuadro, por eso va aparte del resto. */
    val residents: StateFlow<ResidentsUiState> = _residents.asStateFlow()

    init {
        viewModelScope.launch {
            repository.state.collect { state ->
                if (house == null) sim.enter(state, local.value.room, DEFAULT_COLUMN) else sim.sync(state)
                house = state
                publishResidents()
            }
        }
    }

    val uiState: StateFlow<HouseUiState> = combine(repository.state, local, owned) { house, l, owned ->
        HouseUiState(
            loading = false,
            house = house,
            room = l.room,
            box = HouseRules.inBox(owned, house),
            hasFurniture = owned.isNotEmpty() || house.placements.isNotEmpty(),
            selectedId = l.selectedId?.takeIf { id -> house.placements.any { it.id == id && it.room == l.room } },
            panel = l.panel,
            notice = l.notice,
            using = l.using,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HouseUiState())

    /** [nearColumn]: la columna que se ve en el medio del ambiente nuevo (ahí aparecen los habitantes). */
    fun onRoomSelected(room: RoomId, nearColumn: Int?) {
        local.update { it.copy(room = room, selectedId = null) }
        house?.let { sim.enter(it, room, nearColumn ?: DEFAULT_COLUMN) }
        publishResidents()
    }

    /** Avanza a los habitantes; la pantalla lo llama en cada cuadro. */
    fun onFrame(seconds: Float) {
        for (arrival in sim.update(seconds.coerceAtMost(MAX_FRAME_SECONDS))) {
            if (arrival.resident in FurnitureUse.usersOf(arrival.kind)) openUse(arrival.kind, arrival.resident)
        }
        publishResidents()
    }

    fun onAnimationsReady(kinds: Set<FurnitureKind>) {
        animated = kinds
    }

    fun onUseClosed() {
        sounds.loop(null)
        local.update { it.copy(using = null) }
    }

    private fun openUse(kind: FurnitureKind, resident: Resident) {
        if (kind !in animated) return
        val sound = HouseSoundCues.use(resident, kind)
        if (sound in HouseSoundCues.repeating) sounds.loop(sound) else sounds.play(sound)
        local.update { it.copy(using = FurnitureInUse(kind, resident)) }
    }

    /** Tocar a un habitante lo elige; tocarlo otra vez lo suelta. */
    fun onResidentTap(resident: Resident) {
        val selected = if (_residents.value.selected == resident) null else resident
        sim.held = selected
        _residents.update { it.copy(selected = selected) }
        if (selected != null) {
            local.update { it.copy(selectedId = null) }
            sounds.play(if (resident.isCat) GameSound.Meow else GameSound.ResidentSelect)
        }
    }

    fun onResidentWalk(cell: Cell) {
        val resident = _residents.value.selected ?: return
        if (!sim.walkTo(resident, cell)) sounds.play(GameSound.CantReach)
        publishResidents()
    }

    /** Con un habitante elegido, tocar un mueble lo manda a usarlo: al llegar se abre su animación. */
    fun onResidentUse(itemId: Long) {
        val resident = _residents.value.selected ?: return
        if (!sim.use(resident, itemId)) sounds.play(GameSound.CantReach)
        publishResidents()
    }

    private fun publishResidents() = _residents.update { it.copy(residents = sim.snapshot()) }

    fun onPanelSelected(panel: HousePanel) = local.update { it.copy(panel = panel) }

    fun onSelect(id: Long?) {
        local.update { it.copy(selectedId = id) }
        if (id != null && _residents.value.selected != null) {
            sim.held = null
            _residents.update { it.copy(selected = null) }
        }
    }

    fun onNoticeShown() = local.update { it.copy(notice = null) }

    /** [nearColumn]: la columna que se ve en el medio; el mueble va lo más cerca posible de ella. */
    fun onAddFurniture(kind: FurnitureKind, nearColumn: Int?) {
        val room = local.value.room
        edit(R.string.house_no_room, { HouseRules.placeAnywhere(it, room, kind, nearColumn) }) { house ->
            sounds.play(GameSound.FurniturePlace)
            val placed = house.placements.lastOrNull { it.kind == kind }
            local.update { it.copy(selectedId = placed?.id) }
        }
    }

    fun onMove(id: Long, x: Int, y: Int) = edit(null, { HouseRules.move(it, id, x, y) }) { sounds.play(GameSound.FurniturePlace) }

    /** Apoya la cosa chica [id] en el lugar [spot] del mueble [supportId]. */
    fun onPutOn(id: Long, supportId: Long, spot: Int) =
        edit(null, { HouseRules.putOn(it, id, supportId, spot) }) { sounds.play(GameSound.FurniturePlace) }

    fun onRotate() {
        val id = local.value.selectedId ?: return
        edit(R.string.house_cannot_rotate, { HouseRules.rotate(it, id) }) { sounds.play(GameSound.FurnitureRotate) }
    }

    /** Vacía el ambiente que se ve: todo vuelve a la caja. */
    fun onStoreAll() {
        val room = uiState.value.room
        edit(null, { HouseRules.storeAll(it, room) }) {
            sounds.play(GameSound.FurnitureStore)
            local.update { it.copy(selectedId = null) }
        }
    }

    fun onStore() {
        val id = local.value.selectedId ?: return
        edit(null, { HouseRules.store(it, id) }) {
            sounds.play(GameSound.FurnitureStore)
            local.update { it.copy(selectedId = null) }
        }
    }

    /** Agranda o achica el ambiente que se ve. Al achicar, los muebles tienen que entrar. */
    fun onResize(size: RoomSize) {
        val room = local.value.room
        edit(R.string.house_resize_blocked, { HouseRules.resize(it, room, size) })
    }

    fun onFloorSelected(floor: FloorStyle) {
        val room = local.value.room
        edit(null, { HouseRules.setFloor(it, room, floor) })
    }

    /**
     * Aplica [change] sobre lo guardado. Si devuelve `null` no cambia nada y muestra [whenRejected]
     * (si hay); si se guardó, llama a [onDone] con la casa nueva.
     */
    private fun edit(
        @StringRes whenRejected: Int?,
        change: (HouseState) -> HouseState?,
        onDone: (HouseState) -> Unit = {},
    ) {
        viewModelScope.launch {
            var result: HouseState? = null
            try {
                repository.update { house -> change(house).also { result = it } ?: house }
            } catch (e: IOException) {
                local.update { it.copy(notice = R.string.house_save_failed) }
                return@launch
            }
            val saved = result
            if (saved == null) {
                if (whenRejected != null) local.update { it.copy(notice = whenRejected) }
            } else {
                onDone(saved)
            }
        }
    }
}
