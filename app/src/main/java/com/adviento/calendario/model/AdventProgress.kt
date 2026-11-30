package com.adviento.calendario.model

/**
 * Progreso de las 24 puertas y de la billetera de vales: [redeemedVouchers] cuenta cuántos de
 * cada tipo se canjearon en total.
 */
data class AdventProgress(
    private val days: Map<Int, DayProgress> = emptyMap(),
    val redeemedVouchers: Map<VoucherKind, Int> = emptyMap(),
) {
    fun day(number: Int): DayProgress = days[number] ?: DayProgress()

    fun with(number: Int, progress: DayProgress): AdventProgress = copy(days = days + (number to progress))

    fun entries(): Map<Int, DayProgress> = days

    /** Vales que quedan para canjear, por tipo; solo los que tienen al menos uno. */
    fun availableVouchers(): Map<VoucherKind, Int> =
        days.values
            .flatMap { it.vouchers.orEmpty() }
            .groupingBy { it }
            .eachCount()
            .mapValues { (kind, won) -> won - (redeemedVouchers[kind] ?: 0) }
            .filterValues { it > 0 }

    fun redeem(kind: VoucherKind): AdventProgress =
        copy(redeemedVouchers = redeemedVouchers + (kind to (redeemedVouchers[kind] ?: 0) + 1))
}
