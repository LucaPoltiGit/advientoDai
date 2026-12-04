package com.adviento.calendario.domain.usecase

import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.model.VoucherKind
import kotlin.random.Random

/**
 * La ruleta del día: entre [MIN] y [MAX] vales de tipos al azar (se pueden repetir), más los
 * vales extra de los días especiales ([VoucherPlan]).
 */
class DrawVouchersUseCase(
    private val progressRepository: ProgressRepository,
    private val random: Random = Random.Default,
) {
    /**
     * Reparte los vales la primera vez y los guarda; después devuelve siempre los mismos.
     * Devuelve `null` si la puerta todavía no se abrió.
     */
    suspend operator fun invoke(day: Int): List<VoucherKind>? {
        var result: List<VoucherKind>? = null
        progressRepository.update { progress ->
            val current = progress.day(day)
            when {
                !current.isOpened -> progress.also { result = null }
                current.vouchers != null -> progress.also { result = current.vouchers }
                else -> {
                    val spun = if (VoucherPlan.spinsRoulette(day)) {
                        List(random.nextInt(MIN, MAX + 1)) { VoucherKind.prizes.random(random) }
                    } else {
                        emptyList()
                    }
                    val drawn = spun + VoucherPlan.bonus(day)
                    result = drawn
                    progress.with(day, current.copy(vouchers = drawn))
                }
            }
        }
        return result
    }

    /** Solo para el Tester: vuelve a cerrar la caja del día para tirar de nuevo. */
    suspend fun clear(day: Int) {
        progressRepository.update { progress ->
            val current = progress.day(day)
            if (current.vouchers == null) progress else progress.with(day, current.copy(vouchers = null))
        }
    }

    companion object {
        const val MIN = 1
        const val MAX = 3
    }
}
