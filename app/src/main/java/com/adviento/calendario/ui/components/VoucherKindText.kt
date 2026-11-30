package com.adviento.calendario.ui.components

import androidx.annotation.StringRes
import com.adviento.calendario.R
import com.adviento.calendario.model.VoucherKind

@StringRes
fun VoucherKind.titleRes(): Int = when (this) {
    VoucherKind.Kisses -> R.string.voucher_kind_kisses
    VoucherKind.Hugs -> R.string.voucher_kind_hugs
    VoucherKind.Mate -> R.string.voucher_kind_mate
    VoucherKind.Massage -> R.string.voucher_kind_massage
    VoucherKind.Tickles -> R.string.voucher_kind_tickles
    VoucherKind.Movie -> R.string.voucher_kind_movie
    VoucherKind.NoPhones -> R.string.voucher_kind_no_phones
    VoucherKind.BoardGame -> R.string.voucher_kind_board_game
    VoucherKind.Food -> R.string.voucher_kind_food
}
