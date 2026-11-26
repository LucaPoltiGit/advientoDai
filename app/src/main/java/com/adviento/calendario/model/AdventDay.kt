package com.adviento.calendario.model

import com.adviento.calendario.core.constants.FIRST_DAY
import com.adviento.calendario.core.constants.LAST_DAY
import com.adviento.calendario.core.helper.normalizeCode
import kotlinx.serialization.Serializable

@Serializable
data class AdventDay(
    val day: Int,
    val code: String,
    val drawing: Drawing,
    val stickers: List<Sticker>,
    val voucher: Voucher,
    val phrase: String,
    val hint: String,
    val gift: PhysicalGift? = null,
    val easterEggRef: String? = null,
) {
    init {
        require(day in FIRST_DAY..LAST_DAY) { "El día $day está fuera de $FIRST_DAY..$LAST_DAY" }
        require(normalizeCode(code).isNotEmpty()) { "El día $day no tiene código" }
        require(stickers.isNotEmpty()) { "El día $day no tiene stickers" }
    }
}

@Serializable
data class Drawing(val asset: String, val title: String)

@Serializable
data class Sticker(
    val asset: String,
    val description: String,
    /** De 1 a 3 emojis: WhatsApp los usa para sugerir el sticker. */
    val emojis: List<String> = listOf("🎄"),
)

@Serializable
data class Voucher(val title: String, val description: String)

@Serializable
data class PhysicalGift(val description: String)
