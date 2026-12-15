package com.adviento.calendario.model.house

/**
 * Los muebles de la casa del juego del 16, en el orden en que se ganan (3 por nivel, del 16 al 24).
 * [width] y [depth] son las celdas que ocupa de frente: de costado se dan vuelta. La profundidad sale
 * de la proporción del dibujo de costado, así el mueble no cambia de tamaño al girarlo.
 * [key] es el nombre de sus imágenes (`house/furniture/<key>_<vista>.webp`).
 *
 * Los nombres se guardan en `house.json`: no renombrar los que ya existen.
 */
enum class FurnitureKind(
    val key: String,
    val width: Int,
    val depth: Int,
    val day: Int,
    /** Va colgado en la pared del fondo: solo en la primera fila y sin chocar con lo del piso. */
    val onWall: Boolean = false,
    val facings: List<Facing> = Facing.entries,
) {
    Bed("bed", 2, 2, 16),
    Nightstand("nightstand", 1, 1, 16),
    CatBed("cat_bed", 1, 1, 16),
    Fridge("fridge", 1, 1, 17),
    Stove("stove", 1, 1, 17),
    CatBowls("cat_bowls", 2, 1, 17),
    Washer("washer", 1, 1, 18),
    Toilet("toilet", 1, 2, 18),
    Sink("sink", 1, 1, 18),
    Shower("shower", 2, 2, 19),
    DiningTable("dining_table", 3, 3, 19),
    Sofa("sofa", 2, 1, 19),
    Armchair("armchair", 1, 1, 20),
    Tv("tv", 2, 1, 20, onWall = true, facings = listOf(Facing.Front)),
    Bookcase("bookcase", 2, 1, 20),
    Desk("desk", 2, 2, 21),
    Bookbinding("bookbinding", 2, 2, 21),
    Wardrobe("wardrobe", 2, 1, 21),
    Mirror("mirror", 1, 1, 22),
    Vanity("vanity", 2, 2, 22),
    EggChair("egg_chair", 2, 2, 22),

    /** Sus costados venían mal girados: se usa de frente y de espaldas. */
    CatTower("cat_tower", 1, 1, 23, facings = listOf(Facing.Front, Facing.Back)),

    /** Una sola vista. */
    AvocadoTree("avocado_tree", 2, 2, 23, facings = listOf(Facing.Front)),
    Pool("pool", 3, 3, 23),
    Lounger("lounger", 1, 2, 24),
    Counter("counter", 1, 1, 24),

    /** El pino de la pestaña Arbolito, decorado igual que ahí: su imagen la dibuja la app. */
    ChristmasTree("christmas_tree", 2, 2, 24, facings = listOf(Facing.Front)),
}

/** Hacia dónde mira el frente del mueble. */
enum class Facing {
    /** Hacia quien mira la pantalla. */
    Front,

    /** El frente mira hacia la izquierda de la pantalla. */
    Left,

    /** De espaldas. */
    Back,

    /** El frente mira hacia la derecha de la pantalla. */
    Right,
}
