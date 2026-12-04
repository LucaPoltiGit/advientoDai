package com.adviento.calendario.ui.screens.tree

import com.adviento.calendario.domain.tree.TreeKit
import com.adviento.calendario.model.GarlandWidth
import com.adviento.calendario.model.TreeItem

sealed interface TreeUiState {
    data object Loading : TreeUiState
    data object StorageError : TreeUiState

    data class Ready(
        val items: List<TreeItem>,
        /** Paquetes ganados, en orden de día. */
        val kits: List<TreeKit>,
        /** Bolitas ganadas que todavía no están colgadas. */
        val trayOrnaments: List<String>,
        val tool: TreeTool,
        val selectedOrnament: String?,
        val garlandColorDay: Int?,
        val garlandWidth: GarlandWidth,
        val lightsColorDay: Int?,
        val lightsOn: Boolean,
        val nightMode: Boolean,
        val canUndo: Boolean,
        /** Paquetes ganados que todavía no se mostraron con el cartel. */
        val newKits: List<TreeKit>,
        val saveFailed: Boolean,
    ) : TreeUiState {
        val hasKits: Boolean get() = kits.isNotEmpty()
    }
}

enum class TreeTool { Ornaments, Garland, Lights, Eraser }
