package com.adviento.calendario.model

import java.time.Instant

data class DayProgress(
    val openedAt: Instant? = null,
    val codeValidatedAt: Instant? = null,
    /** Cuándo se resolvió el ahorcado o el puzzle, o se pidió la pista extra de la adivinanza. */
    val hintSolvedAt: Instant? = null,
    /** Lo que repartió la ruleta del día; `null` mientras la caja siga cerrada. */
    val vouchers: List<VoucherKind>? = null,
    val note: String? = null,
    val photoUri: String? = null,
) {
    val isOpened: Boolean get() = openedAt != null

    /** El código es lo único que revela dibujo y stickers. */
    val isRevealed: Boolean get() = codeValidatedAt != null

    val isHintSolved: Boolean get() = hintSolvedAt != null
}
