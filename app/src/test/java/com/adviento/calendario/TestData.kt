package com.adviento.calendario

import com.adviento.calendario.model.AdventCalendar
import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.model.Drawing
import com.adviento.calendario.model.PhysicalGift
import com.adviento.calendario.model.Sticker
import com.adviento.calendario.model.Voucher

fun testDay(
    day: Int,
    code: String = "CODIGO-$day",
    stickers: List<Sticker> = listOf(Sticker("stickers/$day.webp", "Sticker $day")),
    gift: PhysicalGift? = null,
) = AdventDay(
    day = day,
    code = code,
    drawing = Drawing("drawings/$day.webp", "Dibujo $day"),
    stickers = stickers,
    voucher = Voucher("Vale $day", "Detalle $day"),
    phrase = "Frase $day",
    hint = "Pista $day",
    gift = gift,
)

fun testCalendar(giftDay: Int = 5) = AdventCalendar(
    (1..24).map { testDay(it, gift = if (it == giftDay) PhysicalGift("Regalo") else null) },
)
