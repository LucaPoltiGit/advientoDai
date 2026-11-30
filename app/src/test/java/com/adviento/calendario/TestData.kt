package com.adviento.calendario

import com.adviento.calendario.model.AdventCalendar
import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.Drawing

fun testDay(day: Int, code: String = "CODIGO-$day") = AdventDay(
    day = day,
    code = code,
    drawing = Drawing("drawings/$day.webp", "Dibujo $day"),
    hint = DayHint.Riddle("Pista $day", "Extra $day", "Lugar $day"),
)

fun testCalendar() = AdventCalendar((1..24).map { testDay(it) })
