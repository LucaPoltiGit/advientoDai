package com.adviento.calendario.model.house

/** Quienes viven en la casa y caminan por los ambientes. */
enum class Resident(val isCat: Boolean) {
    Dai(isCat = false),
    Pistacho(isCat = true),
    Almendra(isCat = true),
}
