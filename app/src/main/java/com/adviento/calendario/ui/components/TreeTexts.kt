package com.adviento.calendario.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.adviento.calendario.R
import com.adviento.calendario.core.constants.FIRST_TREE_DAY

@StringRes
fun packNameRes(pack: String): Int = when (pack) {
    "navidad" -> R.string.tree_pack_navidad
    "gatitos" -> R.string.tree_pack_gatitos
    "fruta" -> R.string.tree_pack_fruta
    "caramelo" -> R.string.tree_pack_caramelo
    "animales" -> R.string.tree_pack_animales
    "flores" -> R.string.tree_pack_flores
    "estaciones" -> R.string.tree_pack_estaciones
    "comida" -> R.string.tree_pack_comida
    "lanas" -> R.string.tree_pack_lanas
    "deporte" -> R.string.tree_pack_deporte
    "verdura" -> R.string.tree_pack_verdura
    "cuadriculado" -> R.string.tree_pack_cuadriculado
    "instrumentos" -> R.string.tree_pack_instrumentos
    "mar" -> R.string.tree_pack_mar
    "espacio" -> R.string.tree_pack_espacio
    "cuadros" -> R.string.tree_pack_cuadros
    else -> R.string.tree_pack_navidad2
}

/** "Bolita 3 del paquete Gatitos", a partir de `gatitos_3`. */
@Composable
fun ornamentDescription(ornamentId: String): String = stringResource(
    R.string.tree_ornament_description,
    ornamentId.substringAfterLast('_').toIntOrNull() ?: 1,
    stringResource(packNameRes(ornamentId.substringBeforeLast('_'))),
)

@Composable
fun garlandColorName(colorDay: Int): String =
    stringArrayResource(R.array.tree_garland_colors).let { it[(colorDay - FIRST_TREE_DAY).coerceIn(it.indices)] }

@Composable
fun lightsColorName(colorDay: Int): String =
    stringArrayResource(R.array.tree_light_colors).let { it[(colorDay - FIRST_TREE_DAY).coerceIn(it.indices)] }
