package com.adviento.calendario.model

/** Tipos de vale. Los [unlimited] están siempre y canjearlos no los descuenta. */
enum class VoucherKind(val unlimited: Boolean = false) {
    Kisses(unlimited = true),
    Hugs(unlimited = true),
    Mate,
    Massage,
    Tickles,
    Movie,
    NoPhones,
    BoardGame,
    Food,
    ;

    companion object {
        /** Los que reparte la ruleta de cada día. */
        val prizes: List<VoucherKind> = entries.filterNot { it.unlimited }
    }
}
