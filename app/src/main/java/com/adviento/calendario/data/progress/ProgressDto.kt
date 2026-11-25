package com.adviento.calendario.data.progress

import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import java.time.Instant
import kotlinx.serialization.Serializable

@Serializable
internal data class ProgressDto(val days: Map<Int, DayProgressDto> = emptyMap())

@Serializable
internal data class DayProgressDto(
    val openedAt: Long? = null,
    val codeValidatedAt: Long? = null,
    val voucherRedeemedAt: Long? = null,
    val note: String? = null,
    val photoUri: String? = null,
)

internal fun ProgressDto.toModel() = AdventProgress(
    days.mapValues { (_, day) ->
        DayProgress(
            openedAt = day.openedAt?.let(Instant::ofEpochMilli),
            codeValidatedAt = day.codeValidatedAt?.let(Instant::ofEpochMilli),
            voucherRedeemedAt = day.voucherRedeemedAt?.let(Instant::ofEpochMilli),
            note = day.note,
            photoUri = day.photoUri,
        )
    },
)

internal fun AdventProgress.toDto() = ProgressDto(
    entries().mapValues { (_, day) ->
        DayProgressDto(
            openedAt = day.openedAt?.toEpochMilli(),
            codeValidatedAt = day.codeValidatedAt?.toEpochMilli(),
            voucherRedeemedAt = day.voucherRedeemedAt?.toEpochMilli(),
            note = day.note,
            photoUri = day.photoUri,
        )
    },
)
