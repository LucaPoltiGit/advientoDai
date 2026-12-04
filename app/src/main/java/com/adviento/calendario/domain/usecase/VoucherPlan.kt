package com.adviento.calendario.domain.usecase

import com.adviento.calendario.core.constants.FIRST_TREE_DAY
import com.adviento.calendario.core.constants.LAST_DAY
import com.adviento.calendario.model.VoucherKind

/**
 * Qué trae la caja de cada día. El 8 no gira la ruleta: invita a armar el arbolito y regala un
 * vale de cada tipo. El 24 gira como siempre y suma, además, uno de cada tipo.
 */
object VoucherPlan {
    fun spinsRoulette(day: Int): Boolean = day != FIRST_TREE_DAY

    fun invitesToTree(day: Int): Boolean = day == FIRST_TREE_DAY

    fun bonus(day: Int): List<VoucherKind> =
        if (day == FIRST_TREE_DAY || day == LAST_DAY) VoucherKind.prizes else emptyList()
}
