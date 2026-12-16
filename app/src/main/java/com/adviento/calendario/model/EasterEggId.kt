package com.adviento.calendario.model

/** Guiños internos. El orden es el de la pantalla Encontrados. */
enum class EasterEggId {
    BlackCat,
    Pigeon,
    Wire,
    Roma,
    Uiiai,
    Granny,
    Cockroach,
    SadCat,
    Alexa,
    Rocks,
    ClapCat,
    Coffee,
    Burger,
    Owl,
    Orange,
    Cassie,

    // v2 (parte 3).
    Headphones,
    DancingCat,
    Capybara,
    Sheep,
    Raccoon,
    Piano,
    Sunflower,

    // Diciembre (4/12).
    Monkey,
    Duck,

    // Diciembre (16/12).
    CapDuck,
    Heartbroken,
    Ghost,
    PumpkinCats,
    Platypus,
    CocoCats,
    LostRiders,

    /** Reactivo: aparece al tocar varias veces una puerta bloqueada; no entra en el sorteo. */
    ImpatientDoor,
    ;

    companion object {
        /** Los que se sortean al abrir la app. */
        val sessionEggs: List<EasterEggId> = entries - ImpatientDoor
    }
}
