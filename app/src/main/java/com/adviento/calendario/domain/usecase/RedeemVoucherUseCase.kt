package com.adviento.calendario.domain.usecase

import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.model.VoucherKind

class RedeemVoucherUseCase(private val progressRepository: ProgressRepository) {
    /**
     * Descuenta un vale de [kind]. Los ilimitados no se descuentan. Devuelve `false` si no
     * quedaba ninguno.
     */
    suspend operator fun invoke(kind: VoucherKind): Boolean {
        if (kind.unlimited) return true
        var redeemed = false
        progressRepository.update { progress ->
            if ((progress.availableVouchers()[kind] ?: 0) > 0) {
                redeemed = true
                progress.redeem(kind)
            } else {
                progress.also { redeemed = false }
            }
        }
        return redeemed
    }
}
