package com.adviento.calendario.data.progress

import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.model.VoucherKind
import java.time.Instant
import kotlinx.serialization.Serializable

@Serializable
internal data class ProgressDto(
    val days: Map<Int, DayProgressDto> = emptyMap(),
    val redeemedVouchers: Map<String, Int> = emptyMap(),
)

@Serializable
internal data class DayProgressDto(
    val openedAt: Long? = null,
    val codeValidatedAt: Long? = null,
    val hintSolvedAt: Long? = null,
    val vouchers: List<String>? = null,
    val note: String? = null,
    val photoUri: String? = null,
)

/** Un nombre de vale que esta versión no conoce se ignora en vez de romper el progreso. */
private fun voucherKindOf(name: String): VoucherKind? = VoucherKind.entries.firstOrNull { it.name == name }

internal fun ProgressDto.toModel() = AdventProgress(
    days = days.mapValues { (_, day) ->
        DayProgress(
            openedAt = day.openedAt?.let(Instant::ofEpochMilli),
            codeValidatedAt = day.codeValidatedAt?.let(Instant::ofEpochMilli),
            hintSolvedAt = day.hintSolvedAt?.let(Instant::ofEpochMilli),
            vouchers = day.vouchers?.mapNotNull(::voucherKindOf),
            note = day.note,
            photoUri = day.photoUri,
        )
    },
    redeemedVouchers = redeemedVouchers
        .mapNotNull { (name, count) -> voucherKindOf(name)?.let { it to count } }
        .toMap(),
)

internal fun AdventProgress.toDto() = ProgressDto(
    days = entries().mapValues { (_, day) ->
        DayProgressDto(
            openedAt = day.openedAt?.toEpochMilli(),
            codeValidatedAt = day.codeValidatedAt?.toEpochMilli(),
            hintSolvedAt = day.hintSolvedAt?.toEpochMilli(),
            vouchers = day.vouchers?.map { it.name },
            note = day.note,
            photoUri = day.photoUri,
        )
    },
    redeemedVouchers = redeemedVouchers.mapKeys { (kind, _) -> kind.name },
)
