package com.adviento.calendario.domain.platformer

/** Qué hay en cada celda fija del nivel. */
enum class TileType { Empty, Ground, Brick, Platform }

/** Ambiente del nivel: elige fondo, bloques y adornos. */
enum class PlatformerScene { Yard, Warehouse, Rooftops }

/** Color que une un botón con su puerta. */
enum class SwitchColor { Red, Blue, Yellow }

data class Cell(val x: Int, val y: Int)

/** Botón o puerta de un color, en la celda de abajo (la puerta ocupa esa y las 2 de arriba). */
data class ColoredCell(val cell: Cell, val color: SwitchColor)

/**
 * Adorno que no se toca. [x] es el centro y [y] la línea donde apoya, en bloques; [height] su alto
 * en bloques. [front] lo dibuja delante de los personajes.
 */
data class Decoration(
    val name: String,
    val x: Float,
    val y: Float,
    val height: Float,
    val front: Boolean = false,
)

/**
 * Nivel ya armado. Coordenadas en bloques: x hacia la derecha, y hacia abajo; la celda (x, y)
 * ocupa de x a x+1 y de y a y+1.
 */
class PlatformerLevel(
    val width: Int,
    val height: Int,
    private val tiles: List<TileType>,
    val start: Cell,
    val crates: List<Cell>,
    val fragileCrates: List<Cell>,
    val buttons: List<ColoredCell>,
    val doors: List<ColoredCell>,
    val enemies: List<Cell>,
    val goal: Cell,
    val checkpoints: List<Cell>,
    /** Monedas, de izquierda a derecha: la primera es la moneda 1 del nivel. */
    val coins: List<Cell>,
    val decorations: List<Decoration>,
    val scene: PlatformerScene = PlatformerScene.Yard,
) {
    fun tile(x: Int, y: Int): TileType =
        if (x !in 0 until width || y !in 0 until height) TileType.Empty else tiles[y * width + x]

    companion object {
        /**
         * Arma un nivel desde filas de texto, todas del mismo largo:
         * `#` suelo, `B` ladrillo, `=` plataforma (se atraviesa desde abajo), `P` inicio,
         * `C` caja para empujar, `F` caja frágil, `E` Pelusa, `S` punto de guardado,
         * `G` meta (2×2, esquina de abajo a la izquierda), `o` moneda, botones `r` `a` `y` y puertas
         * `R` `A` `Y` (rojo, azul, amarillo; la puerta se marca en su celda de abajo y mide 3 de alto).
         */
        fun parse(
            rows: List<String>,
            decorations: List<Decoration> = emptyList(),
            scene: PlatformerScene = PlatformerScene.Yard,
        ): PlatformerLevel {
            require(rows.isNotEmpty()) { "Nivel vacío" }
            val width = rows.first().length
            require(rows.all { it.length == width }) { "Todas las filas tienen que medir lo mismo" }
            val tiles = ArrayList<TileType>(width * rows.size)
            var start: Cell? = null
            var goal: Cell? = null
            val crates = mutableListOf<Cell>()
            val fragile = mutableListOf<Cell>()
            val buttons = mutableListOf<ColoredCell>()
            val doors = mutableListOf<ColoredCell>()
            val enemies = mutableListOf<Cell>()
            val checkpoints = mutableListOf<Cell>()
            val coins = mutableListOf<Cell>()
            rows.forEachIndexed { y, row ->
                row.forEachIndexed { x, char ->
                    val cell = Cell(x, y)
                    tiles += when (char) {
                        '#' -> TileType.Ground
                        'B' -> TileType.Brick
                        '=' -> TileType.Platform
                        else -> TileType.Empty
                    }
                    when (char) {
                        'P' -> start = cell
                        'G' -> goal = cell
                        'C' -> crates += cell
                        'F' -> fragile += cell
                        'E' -> enemies += cell
                        'S' -> checkpoints += cell
                        'o' -> coins += cell
                        'r' -> buttons += ColoredCell(cell, SwitchColor.Red)
                        'a' -> buttons += ColoredCell(cell, SwitchColor.Blue)
                        'y' -> buttons += ColoredCell(cell, SwitchColor.Yellow)
                        'R' -> doors += ColoredCell(cell, SwitchColor.Red)
                        'A' -> doors += ColoredCell(cell, SwitchColor.Blue)
                        'Y' -> doors += ColoredCell(cell, SwitchColor.Yellow)
                    }
                }
            }
            return PlatformerLevel(
                width = width,
                height = rows.size,
                tiles = tiles,
                start = requireNotNull(start) { "Falta el inicio (P)" },
                crates = crates,
                fragileCrates = fragile,
                buttons = buttons,
                doors = doors,
                enemies = enemies,
                goal = requireNotNull(goal) { "Falta la meta (G)" },
                checkpoints = checkpoints,
                coins = coins.sortedWith(compareBy({ it.x }, { it.y })),
                decorations = decorations,
                scene = scene,
            )
        }
    }
}
