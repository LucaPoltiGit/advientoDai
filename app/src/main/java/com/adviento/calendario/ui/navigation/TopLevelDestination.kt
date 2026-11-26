package com.adviento.calendario.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.adviento.calendario.R

/** Destinos de la barra inferior, en su orden. */
enum class TopLevelDestination(val route: Any, @param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    Calendar(CalendarRoute, R.string.nav_calendar, R.drawable.ic_nav_calendar),
    Album(AlbumRoute, R.string.nav_album, R.drawable.ic_nav_album),
    Vouchers(VouchersRoute, R.string.nav_vouchers, R.drawable.ic_nav_vouchers),
    Stickers(StickersRoute, R.string.nav_stickers, R.drawable.ic_nav_stickers),
}
