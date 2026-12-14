package com.adviento.calendario.ui.screens.machine

import com.adviento.calendario.domain.game16.PachinkoBall
import com.adviento.calendario.model.house.FurnitureKind

sealed interface MachinePhase {
    /** Esperando que se tire una moneda (el lanzador va y viene). */
    data object Ready : MachinePhase

    data object Dropping : MachinePhase

    /** Cayó en el casillero de [kind]: ya se guardó. */
    data class Won(val kind: FurnitureKind) : MachinePhase
}

data class MachineUiState(
    val loading: Boolean = true,
    val coins: Int = 0,
    /** El mueble de cada casillero (vacío si no queda ninguno por ganar). */
    val slots: List<FurnitureKind> = emptyList(),
    val phase: MachinePhase = MachinePhase.Ready,
    val ball: PachinkoBall? = null,
    /** Dónde está el lanzador, en unidades del tablero. */
    val launcherX: Float = 3.5f,
) {
    val noPrizes: Boolean get() = !loading && slots.isEmpty() && phase !is MachinePhase.Won
    val canDrop: Boolean get() = phase == MachinePhase.Ready && coins > 0 && slots.isNotEmpty()
}
