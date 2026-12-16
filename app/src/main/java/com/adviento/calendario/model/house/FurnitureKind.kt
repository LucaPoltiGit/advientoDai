package com.adviento.calendario.model.house

private val ONE_VIEW = listOf(Facing.Front)

/** De dónde sale cada cosa: de la máquina de monedas, de terminar niveles, o estaba en la casa desde el principio. */
enum class FurnitureSource { Machine, Level, Old }

/** Dónde va: en el piso (molesta para caminar), en la pared del fondo o como alfombra (se camina por encima). */
enum class FurnitureLayer { Floor, Wall, Rug }

/**
 * Los muebles y adornos de la casa del juego del 16. Primero los de la máquina, en el orden en que se ganan
 * (3 por nivel, del 16 al 24); después los viejos y los adornos, que no tienen animación de uso.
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
    /** Desde qué nivel lo puede dar la máquina (0 si no sale de ahí). */
    val day: Int = 0,
    /** En la pared, [depth] es cuántas filas de la pared ocupa de alto. */
    val layer: FurnitureLayer = FurnitureLayer.Floor,
    val facings: List<Facing> = Facing.entries,
    val source: FurnitureSource = FurnitureSource.Machine,
    /** Cuántos iguales se pueden tener. */
    val copies: Int = 1,
    /** Cuántas cosas chicas se le pueden apoyar arriba. */
    val spots: Int = 0,
    /** Es una cosa chica: va en el piso o apoyada en algo con [spots]. */
    val small: Boolean = false,
    /** Cuelga del techo: siempre arriba de todo. */
    val hangs: Boolean = false,
) {
    Bed("bed", 2, 2, 16),
    Nightstand("nightstand", 1, 1, 16),
    CatBed("cat_bed", 1, 1, 16),
    Fridge("fridge", 1, 1, 17),
    Stove("stove", 1, 1, 17),
    CatBowls("cat_bowls", 2, 1, 17),
    Washer("washer", 1, 1, 18),
    Toilet("toilet", 1, 1, 18),
    Sink("sink", 1, 1, 18),
    Shower("shower", 2, 2, 19),
    DiningTable("dining_table", 2, 2, 19, spots = 4),
    Sofa("sofa", 2, 1, 19),
    Armchair("armchair", 1, 1, 20),
    Tv("tv", 2, 3, 20, FurnitureLayer.Wall, facings = listOf(Facing.Front)),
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
    Counter("counter", 2, 1, 24),

    /** El pino de la pestaña Arbolito, decorado igual que ahí: su imagen la dibuja la app. */
    ChristmasTree("christmas_tree", 2, 2, 24, facings = listOf(Facing.Front)),

    // Viejos: la casa empieza con estos.
    OldMattress("old_mattress", 2, 2, source = FurnitureSource.Old),
    OldCrate("old_crate", 1, 1, source = FurnitureSource.Old),
    OldCardboard("old_cardboard", 2, 2, layer = FurnitureLayer.Rug, source = FurnitureSource.Old),
    OldStove("old_stove", 1, 1, source = FurnitureSource.Old),
    OldFridge("old_fridge", 1, 1, source = FurnitureSource.Old),
    OldArmchair("old_armchair", 1, 1, source = FurnitureSource.Old),
    OldTv("old_tv", 1, 1, source = FurnitureSource.Old, small = true),
    OldTable("old_table", 2, 1, source = FurnitureSource.Old, spots = 2),
    OldToilet("old_toilet", 1, 1, source = FurnitureSource.Old),
    OldChair("old_chair", 1, 1, source = FurnitureSource.Old),

    // Adornos: se ganan al terminar niveles.
    FloorLamp("floor_lamp", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level),
    Basket("basket", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level),
    Pouf("pouf", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level),
    Scratcher("scratcher", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level),
    RoundRug("round_rug", 2, 2, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level),
    SmallRug("small_rug", 2, 1, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level),

    Plant("plant", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, small = true),
    Books("books", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, small = true),
    Gift("gift", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, small = true),
    YarnBall("yarn_ball", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, small = true),
    Plates("plates", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, small = true),
    Cutlery("cutlery", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, small = true),
    FruitBasket("fruit_basket", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, small = true),
    Towels("towels", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, small = true),
    WaterBottle("water_bottle", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, small = true),
    Thermos("thermos", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, small = true),

    CatPainting("cat_painting", 1, 2, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level),
    Clock("clock", 1, 2, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level),
    LightString("light_string", 2, 2, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level),
    RoundMirror("round_mirror", 1, 2, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level),
    PlantShelf("plant_shelf", 1, 2, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level),
    Bunting("bunting", 2, 2, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level),
    Window("window", 2, 4, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level),
    Wreath("wreath", 1, 2, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level),
    Poster("poster", 1, 3, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level),
    CeilingLamp("ceiling_lamp", 1, 3, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level, hangs = true),
    Rack("rack", 2, 4, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level, spots = 6),
    Shelf("shelf", 2, 1, layer = FurnitureLayer.Wall, facings = ONE_VIEW, source = FurnitureSource.Level, copies = 5, spots = 3),

    PlainCounter("plain_counter", 2, 1, source = FurnitureSource.Level, copies = 6, spots = 3),
    CornerCounter("corner_counter", 1, 1, facings = ONE_VIEW, source = FurnitureSource.Level, copies = 2, spots = 1),

    // Las partes de la alfombra grande: con estas cantidades se arma de 3 x 3 hasta 4 x 4. Se ganan juntas.
    CarpetNorthWest("carpet_nw", 1, 1, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level),
    CarpetNorth("carpet_n", 1, 1, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level, copies = 2),
    CarpetNorthEast("carpet_ne", 1, 1, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level),
    CarpetWest("carpet_w", 1, 1, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level, copies = 2),
    CarpetCenter("carpet_c", 1, 1, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level, copies = 4),
    CarpetEast("carpet_e", 1, 1, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level, copies = 2),
    CarpetSouthWest("carpet_sw", 1, 1, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level),
    CarpetSouth("carpet_s", 1, 1, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level, copies = 2),
    CarpetSouthEast("carpet_se", 1, 1, layer = FurnitureLayer.Rug, facings = ONE_VIEW, source = FurnitureSource.Level),
    ;

    val onWall: Boolean get() = layer == FurnitureLayer.Wall

    /** Una de las partes de la alfombra grande. */
    val isCarpetPiece: Boolean get() = key.startsWith("carpet_")

    companion object {
        /** Los que da la máquina de monedas: uno por moneda. */
        val machine: List<FurnitureKind> = entries.filter { it.source == FurnitureSource.Machine }
    }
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
