package com.adviento.calendario.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.adviento.calendario.R

/**
 * Destinos de la barra inferior, en su orden. Un [shortcut] no es una pestaña: abre una pantalla
 * completa (sin barra) encima, y nunca queda marcado.
 */
enum class TopLevelDestination(
    val route: Any,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    val shortcut: Boolean = false,
) {
    Calendar(CalendarRoute, R.string.nav_calendar, R.drawable.ic_nav_calendar),

    /** Solo aparece desde el 8/12 (`AppContainer.treeTabVisible`). */
    Tree(TreeRoute, R.string.nav_tree, R.drawable.ic_nav_tree),

    /** Atajo al menú del juego; aparece desde el 16/12 (`AppContainer.gameTabVisible`). */
    Game(GameMenuRoute, R.string.nav_game, R.drawable.ic_nav_game, shortcut = true),
    Album(AlbumRoute, R.string.nav_album, R.drawable.ic_nav_album),
    Vouchers(VouchersRoute, R.string.nav_vouchers, R.drawable.ic_nav_vouchers),
    Found(FoundRoute, R.string.nav_found, R.drawable.ic_nav_found),
}
