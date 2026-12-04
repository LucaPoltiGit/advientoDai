package com.adviento.calendario.ui.screens.tree

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.repository.TreeRepository
import com.adviento.calendario.domain.tree.TreeEditor
import com.adviento.calendario.domain.tree.TreeKit
import com.adviento.calendario.domain.tree.TreeUnlockPolicy
import com.adviento.calendario.model.GarlandWidth
import com.adviento.calendario.model.TreeItem
import com.adviento.calendario.model.TreePoint
import com.adviento.calendario.model.TreeState
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TreeViewModel(
    progressRepository: ProgressRepository,
    private val treeRepository: TreeRepository,
    policy: TreeUnlockPolicy,
) : ViewModel() {

    /** Lo elegido en la caja de adornos; vive mientras la pantalla. */
    private data class Tools(
        val tool: TreeTool = TreeTool.Ornaments,
        val ornament: String? = null,
        val garlandColorDay: Int? = null,
        val garlandWidth: GarlandWidth = GarlandWidth.Medium,
        val lightsColorDay: Int? = null,
        val saveFailed: Boolean = false,
    )

    private val tools = MutableStateFlow(Tools())

    /** Estados anteriores de los adornos, para Deshacer (solo durante esta visita). */
    private val history = MutableStateFlow<List<List<TreeItem>>>(emptyList())

    private val kits: StateFlow<List<TreeKit>> = progressRepository.progress
        .map(policy::earnedKits)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val uiState: StateFlow<TreeUiState> = combine(
        progressRepository.progress.map(policy::earnedKits),
        treeRepository.state,
        tools,
        history,
    ) { kits, tree, tools, history -> readyState(kits, tree, tools, history.isNotEmpty()) as TreeUiState }
        .catch { error -> if (error is IOException) emit(TreeUiState.StorageError) else throw error }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), TreeUiState.Loading)

    fun onToolSelected(tool: TreeTool) = tools.update { it.copy(tool = tool) }

    fun onOrnamentSelected(ornamentId: String) = tools.update { it.copy(ornament = ornamentId, tool = TreeTool.Ornaments) }

    fun onGarlandColorSelected(day: Int) = tools.update { it.copy(garlandColorDay = day, tool = TreeTool.Garland) }

    fun onGarlandWidthSelected(width: GarlandWidth) = tools.update { it.copy(garlandWidth = width, tool = TreeTool.Garland) }

    fun onLightsColorSelected(day: Int) = tools.update { it.copy(lightsColorDay = day, tool = TreeTool.Lights) }

    /** Cuelga la bolita elegida en [at] y elige la siguiente de la bandeja. */
    fun onPlaceOrnament(at: TreePoint) {
        val ready = uiState.value as? TreeUiState.Ready ?: return
        val ornament = ready.selectedOrnament ?: return
        edit { TreeEditor.placeOrnament(it, kits.value, ornament, at) }
        val tray = ready.trayOrnaments
        val next = tray.getOrNull(tray.indexOf(ornament) + 1) ?: tray.firstOrNull { it != ornament }
        tools.update { it.copy(ornament = next) }
    }

    fun onMoveOrnament(id: Long, to: TreePoint) = edit { TreeEditor.moveOrnament(it, id, to) }

    fun onStrokeFinished(points: List<TreePoint>) {
        val ready = uiState.value as? TreeUiState.Ready ?: return
        when (ready.tool) {
            TreeTool.Garland -> ready.garlandColorDay?.let { color ->
                edit { TreeEditor.addGarland(it, kits.value, color, ready.garlandWidth, points) }
            }
            TreeTool.Lights -> ready.lightsColorDay?.let { color ->
                edit { TreeEditor.addLights(it, kits.value, color, points) }
            }
            TreeTool.Ornaments, TreeTool.Eraser -> Unit
        }
    }

    fun onEraseAt(at: TreePoint) = edit { TreeEditor.eraseAt(it, at) }

    fun onUndo() {
        val previous = history.value.lastOrNull() ?: return
        history.update { it.dropLast(1) }
        write { state -> state.copy(items = previous) }
    }

    fun onLightsToggled() = write { it.copy(lightsOn = !it.lightsOn) }

    fun onNightToggled() = write { it.copy(nightMode = !it.nightMode) }

    fun onNewKitsSeen() {
        val days = (uiState.value as? TreeUiState.Ready)?.newKits?.map { it.day } ?: return
        write { it.copy(seenKits = it.seenKits + days) }
    }

    /** Aplica un cambio en los adornos y, si cambió algo, lo deja para Deshacer. */
    private fun edit(change: (TreeState) -> TreeState) = viewModelScope.launch {
        val before = treeRepository.state.first().items
        val failed = !tryWrite(change)
        if (!failed && treeRepository.state.first().items != before) {
            history.update { (it + listOf(before)).takeLast(MAX_UNDO) }
        }
    }

    private fun write(change: (TreeState) -> TreeState) = viewModelScope.launch { tryWrite(change) }

    private suspend fun tryWrite(change: (TreeState) -> TreeState): Boolean = try {
        treeRepository.update(change)
        tools.update { it.copy(saveFailed = false) }
        true
    } catch (e: IOException) {
        tools.update { it.copy(saveFailed = true) }
        false
    }

    private fun readyState(kits: List<TreeKit>, tree: TreeState, tools: Tools, canUndo: Boolean): TreeUiState.Ready {
        val tray = TreeEditor.availableOrnaments(tree, kits)
        val days = kits.map { it.day }
        return TreeUiState.Ready(
            items = tree.items,
            kits = kits,
            trayOrnaments = tray,
            tool = tools.tool,
            selectedOrnament = tools.ornament?.takeIf { it in tray } ?: tray.firstOrNull(),
            garlandColorDay = tools.garlandColorDay?.takeIf { it in days } ?: days.lastOrNull(),
            garlandWidth = tools.garlandWidth,
            lightsColorDay = tools.lightsColorDay?.takeIf { it in days } ?: days.lastOrNull(),
            lightsOn = tree.lightsOn,
            nightMode = tree.nightMode,
            canUndo = canUndo,
            newKits = kits.filterNot { it.day in tree.seenKits },
            saveFailed = tools.saveFailed,
        )
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MAX_UNDO = 50
    }
}
