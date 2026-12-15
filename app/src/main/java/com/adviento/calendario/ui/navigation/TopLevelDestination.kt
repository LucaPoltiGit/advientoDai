package com.adviento.calendario.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.adviento.calendario.R

/**
 * Destinos principales, los de la barra inferior y los del menú. Un [shortcut] abre una pantalla
 * completa (sin barra) encima, y nunca queda marcado.
 */
enum class TopLevelDestination(
    val route: Any,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    val shortcut: Boolean = false,
) {
    Calendar(CalendarRoute, R.string.nav_calendar, R.drawable.ic_nav_calendar),
    Tree(TreeRoute, R.string.nav_tree, R.drawable.ic_nav_tree),
    Game(GameMenuRoute, R.string.nav_game, R.drawable.ic_nav_game, shortcut = true),
    House(HouseRoute(), R.string.nav_house, R.drawable.ic_nav_house, shortcut = true),
    Album(AlbumRoute, R.string.nav_album, R.drawable.ic_nav_album),
    Vouchers(VouchersRoute, R.string.nav_vouchers, R.drawable.ic_nav_vouchers),
    Found(FoundRoute, R.string.nav_found, R.drawable.ic_nav_found),
    HintGames(HintGamesRoute, R.string.nav_hint_games, R.drawable.ic_nav_hint_games),
    Machine(MachineRoute, R.string.nav_machine, R.drawable.ic_nav_machine, shortcut = true),
    Settings(SettingsRoute, R.string.nav_settings, R.drawable.ic_settings, shortcut = true);

    companion object {
        /**
         * La barra inferior. El arbolito se suma el 8/12; desde el 16/12 entran el juego y la casa, y
         * los dibujos y los encontrados pasan al menú.
         */
        fun inBar(treeVisible: Boolean, gameVisible: Boolean): List<TopLevelDestination> = listOfNotNull(
            Calendar,
            Tree.takeIf { treeVisible },
            Game.takeIf { gameVisible },
            House.takeIf { gameVisible },
            Album.takeIf { !gameVisible },
            Vouchers,
            Found.takeIf { !gameVisible },
        )

        /** El menú hamburguesa: lo que no está en la barra. La máquina aparece con el juego. */
        fun inMenu(gameVisible: Boolean): List<TopLevelDestination> = listOfNotNull(
            Album.takeIf { gameVisible },
            Found.takeIf { gameVisible },
            HintGames,
            Machine.takeIf { gameVisible },
            Settings,
        )
    }
}
