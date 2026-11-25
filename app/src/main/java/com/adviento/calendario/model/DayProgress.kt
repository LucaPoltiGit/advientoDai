package com.adviento.calendario.model

import java.time.Instant

data class DayProgress(
    val openedAt: Instant? = null,
    val codeValidatedAt: Instant? = null,
    val voucherRedeemedAt: Instant? = null,
    val note: String? = null,
    val photoUri: String? = null,
) {
    val isOpened: Boolean get() = openedAt != null

    /** El código es lo único que revela dibujo y stickers. */
    val isRevealed: Boolean get() = codeValidatedAt != null
}
