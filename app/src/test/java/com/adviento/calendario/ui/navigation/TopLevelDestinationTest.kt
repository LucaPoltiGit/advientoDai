package com.adviento.calendario.ui.navigation

import com.adviento.calendario.ui.navigation.TopLevelDestination.Album
import com.adviento.calendario.ui.navigation.TopLevelDestination.Calendar
import com.adviento.calendario.ui.navigation.TopLevelDestination.Found
import com.adviento.calendario.ui.navigation.TopLevelDestination.Game
import com.adviento.calendario.ui.navigation.TopLevelDestination.HintGames
import com.adviento.calendario.ui.navigation.TopLevelDestination.House
import com.adviento.calendario.ui.navigation.TopLevelDestination.Machine
import com.adviento.calendario.ui.navigation.TopLevelDestination.Settings
import com.adviento.calendario.ui.navigation.TopLevelDestination.Tree
import com.adviento.calendario.ui.navigation.TopLevelDestination.Vouchers
import org.junit.Assert.assertEquals
import org.junit.Test

class TopLevelDestinationTest {
    @Test
    fun `antes del 16 la barra sigue igual y el menu no repite nada`() {
        assertEquals(listOf(Calendar, Album, Vouchers, Found), TopLevelDestination.inBar(treeVisible = false, gameVisible = false))
        assertEquals(listOf(Calendar, Tree, Album, Vouchers, Found), TopLevelDestination.inBar(treeVisible = true, gameVisible = false))
        assertEquals(listOf(HintGames, Settings), TopLevelDestination.inMenu(gameVisible = false))
    }

    @Test
    fun `desde el 16 entran juego y casa, y dibujos y encontrados pasan al menu`() {
        assertEquals(listOf(Calendar, Tree, Game, House, Vouchers), TopLevelDestination.inBar(treeVisible = true, gameVisible = true))
        assertEquals(listOf(Album, Found, HintGames, Machine, Settings), TopLevelDestination.inMenu(gameVisible = true))
    }
}
