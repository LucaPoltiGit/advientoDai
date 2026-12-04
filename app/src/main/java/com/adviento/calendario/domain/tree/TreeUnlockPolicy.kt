package com.adviento.calendario.domain.tree

import com.adviento.calendario.core.constants.FIRST_TREE_DAY
import com.adviento.calendario.model.AdventProgress

/** Cuándo se ve la pestaña y qué paquetes ya se ganaron. [forceUnlock] la abre entera para probar. */
class TreeUnlockPolicy(private val forceUnlock: Boolean) {

    /** Se ve desde que se habilita la puerta del 8, con el mismo reloj que el calendario. */
    fun isTabVisible(unlockedDays: Set<Int>): Boolean = forceUnlock || FIRST_TREE_DAY in unlockedDays

    /** Cada puerta abierta del 8 en adelante suma su paquete, aunque se abra tarde. */
    fun earnedKits(progress: AdventProgress): List<TreeKit> =
        if (forceUnlock) TreeCatalog.kits else TreeCatalog.kits.filter { progress.day(it.day).openedAt != null }
}
