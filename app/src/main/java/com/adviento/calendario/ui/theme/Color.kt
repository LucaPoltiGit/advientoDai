package com.adviento.calendario.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.adviento.calendario.core.constants.FIRST_TREE_DAY

// Todos los colores de la app, en un solo archivo:
// 1. temas (claro, oscuro y colorido)   2. cajitas del calendario   3. arbolito
// 4. easter eggs   5. minijuegos de las pistas   6. juego del 16 (menú, niveles, máquina y casa)

// ---------------------------------------------------------------- 1. Temas

// Navidad cálida: pino, arándano y dorado de cinta, sobre blanco nieve.
private val Pine = Color(0xFF1E4A3B)
private val PineLight = Color(0xFF9FCDB5)
private val PineNight = Color(0xFF12241D)
private val PineNightRaised = Color(0xFF1B3229)
private val Sage = Color(0xFFDCE9DF)
private val SageDeep = Color(0xFF2C5A47)
private val Cranberry = Color(0xFFA3303F)
private val CranberryLight = Color(0xFFF0A9B1)
private val CranberryPale = Color(0xFFF7E1E1)
private val CranberryDeep = Color(0xFF6E1A27)
private val Gold = Color(0xFFC9A24B)
private val GoldLight = Color(0xFFE6C77E)
private val GoldPale = Color(0xFFF5EBCF)
private val GoldDeep = Color(0xFF5C4614)
private val Snow = Color(0xFFF6F7F3)
private val White = Color(0xFFFFFFFF)
private val Ink = Color(0xFF1C2622)
private val InkMuted = Color(0xFF5B6A63)
private val Frost = Color(0xFFD3DCD5)
private val FrostNight = Color(0xFF3A4D44)
private val SnowMuted = Color(0xFFB9C7BF)
private val Mist = Color(0xFFE6ECE7)
private val MistNight = Color(0xFF263D33)

internal val LightColors = lightColorScheme(
    primary = Pine,
    onPrimary = White,
    primaryContainer = Sage,
    onPrimaryContainer = Pine,
    secondary = Cranberry,
    onSecondary = White,
    secondaryContainer = CranberryPale,
    onSecondaryContainer = CranberryDeep,
    tertiary = Gold,
    onTertiary = Ink,
    tertiaryContainer = GoldPale,
    onTertiaryContainer = GoldDeep,
    background = Snow,
    onBackground = Ink,
    surface = Snow,
    onSurface = Ink,
    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = Mist,
    surfaceContainerHigh = Mist,
    surfaceContainerHighest = Mist,
    surfaceVariant = Sage,
    onSurfaceVariant = InkMuted,
    outline = InkMuted,
    outlineVariant = Frost,
    error = Cranberry,
    onError = White,
)

internal val DarkColors = darkColorScheme(
    primary = PineLight,
    onPrimary = PineNight,
    primaryContainer = SageDeep,
    onPrimaryContainer = Sage,
    secondary = CranberryLight,
    onSecondary = CranberryDeep,
    secondaryContainer = Cranberry,
    onSecondaryContainer = White,
    tertiary = GoldLight,
    onTertiary = PineNight,
    tertiaryContainer = GoldDeep,
    onTertiaryContainer = GoldPale,
    background = PineNight,
    onBackground = Snow,
    surface = PineNight,
    onSurface = Snow,
    surfaceContainerLowest = PineNightRaised,
    surfaceContainerLow = PineNightRaised,
    surfaceContainer = MistNight,
    surfaceContainerHigh = MistNight,
    surfaceContainerHighest = MistNight,
    surfaceVariant = PineNightRaised,
    onSurfaceVariant = SnowMuted,
    outline = SnowMuted,
    outlineVariant = FrostNight,
    error = CranberryLight,
    onError = CranberryDeep,
)

// Tema colorido: frambuesa, mandarina y sol. El fondo es amarillo y los textos van en frambuesa y ciruela.
private val Raspberry = Color(0xFFAD1259)
private val RaspberryDeep = Color(0xFF6E0A38)
private val Bubblegum = Color(0xFFFFC0DB)
private val Tangerine = Color(0xFFB53A06)
private val TangerineDeep = Color(0xFF6B2200)
private val Apricot = Color(0xFFFFCBA4)
private val Marigold = Color(0xFFF08A00)
private val Sun = Color(0xFFFFD84D)
private val SunDeep = Color(0xFF5A3A00)
private val Lemon = Color(0xFFFFEAA6)
private val LemonCream = Color(0xFFFFFAEB)
private val Peach = Color(0xFFFFDDC0)
private val PeachLine = Color(0xFFF3B583)
private val Plum = Color(0xFF3D1426)
private val PlumMuted = Color(0xFF74405A)
private val Cherry = Color(0xFFB3001E)

internal val ColorfulColors = lightColorScheme(
    primary = Raspberry,
    onPrimary = White,
    primaryContainer = Bubblegum,
    onPrimaryContainer = RaspberryDeep,
    secondary = Tangerine,
    onSecondary = White,
    secondaryContainer = Apricot,
    onSecondaryContainer = TangerineDeep,
    tertiary = Marigold,
    onTertiary = Plum,
    tertiaryContainer = Sun,
    onTertiaryContainer = SunDeep,
    background = Lemon,
    onBackground = Plum,
    surface = Lemon,
    onSurface = Plum,
    surfaceContainerLowest = LemonCream,
    surfaceContainerLow = LemonCream,
    surfaceContainer = Peach,
    surfaceContainerHigh = Peach,
    surfaceContainerHighest = Peach,
    surfaceVariant = Peach,
    onSurfaceVariant = PlumMuted,
    outline = PlumMuted,
    outlineVariant = PeachLine,
    error = Cherry,
    onError = White,
)

// ---------------------------------------------------------------- 2. Cajitas del calendario

/**
 * Colores de las cajitas del calendario, inspirados en papel de regalo. Los nombres son los del papel
 * navideño; en el tema colorido, rojo, verde y papel pasan a rosa, naranja y amarillo.
 */
@Immutable
data class DoorColors(
    val red: Color,
    val onRed: Color,
    val green: Color,
    val onGreen: Color,
    val paper: Color,
    val onPaper: Color,
    val ribbon: Color,
    val fold: Color,
)

internal val LightDoorColors = DoorColors(
    red = Color(0xFFB8323F),
    onRed = Color(0xFFFFF8F0),
    green = Color(0xFF1F5C3F),
    onGreen = Color(0xFFFFF8F0),
    paper = Color(0xFFFBF6EC),
    onPaper = Color(0xFFB8323F),
    ribbon = Color(0xFFD8B04F),
    fold = Color(0xFFF1E6CF),
)

internal val DarkDoorColors = DoorColors(
    red = Color(0xFFA42C39),
    onRed = Color(0xFFFFF1E6),
    green = Color(0xFF235E43),
    onGreen = Color(0xFFFFF1E6),
    paper = Color(0xFFEDE5D6),
    onPaper = Color(0xFF9E2A37),
    ribbon = Color(0xFFE2BE63),
    fold = Color(0xFFD9CDB5),
)

internal val ColorfulDoorColors = DoorColors(
    red = Color(0xFFDB2E79),
    onRed = Color(0xFFFFFFFF),
    green = Color(0xFFE3590B),
    onGreen = Color(0xFFFFFFFF),
    paper = Color(0xFFFFC926),
    onPaper = Color(0xFF9A0D4E),
    ribbon = Color(0xFFFFF6D8),
    fold = Color(0xFFFFEFC2),
)

// ---------------------------------------------------------------- 3. Arbolito

/** Colores del arbolito y su living; iguales en modo claro y oscuro (el modo noche es propio). */
object TreeColors {
    /** Luces y sombras que se mezclan con el color de cada adorno. */
    val highlight = White
    val shade = Color(0xFF000000)

    val pineShadow = Color(0xFF143620)
    val pineDeep = Color(0xFF1E4A2A)
    val pineMid = Color(0xFF2D6A34)
    val pineLeaf = Color(0xFF4A8A38)
    val pineTip = Color(0xFF86B94B)
    val pineFrost = Color(0xFFB2D872)
    val trunk = Color(0xFF6B3F25)
    val trunkLight = Color(0xFF94603A)
    val star = Color(0xFFF2C14E)
    val starLight = Color(0xFFFFEAA8)
    val starEdge = Color(0xFFB98A22)

    val wallTop = Color(0xFFEAF1EC)
    val wallBottom = Color(0xFFD6E3DA)
    val wallStripe = Color(0x0D1E4A3B)
    val floor = Color(0xFFC9A57E)
    val floorEdge = Color(0xFFB08A63)
    val nightTop = Color(0xFF0F1A30)
    val nightBottom = Color(0xFF1B2A48)
    val nightFloor = Color(0xFF0B1222)
    val nightFloorEdge = Color(0xFF16213A)
    /** Lo que se superpone al pino y sus adornos con el modo noche. */
    val nightVeil = Color(0xFF07101F)
    val groundShadow = Color(0x33000000)
    /** Íconos y textos sobre el cuarto a oscuras. */
    val nightInk = Color(0xFFE8EEF8)

    val wire = Color(0xFF1B3423)
    val bulbCap = Color(0xFF8D8A80)
    val bulbOff = Color(0xFF4A4A4E)
    val sparkle = Color(0xFFFFFFFF)

    /** Un color de guirnalda por paquete, del día 8 al 24; el 24 es arcoíris. */
    private val garlands = listOf(
        listOf(Color(0xFFE2B347)), listOf(Color(0xFFD4344A)), listOf(Color(0xFFC9D1D9)),
        listOf(Color(0xFF3FA65A)), listOf(Color(0xFFF28DB2)), listOf(Color(0xFF6EC3EF)),
        listOf(Color(0xFF9B6BD3)), listOf(Color(0xFFC8743A)), listOf(Color(0xFFF4F6F8)),
        listOf(Color(0xFF2FB8AC)), listOf(Color(0xFFF28A2E)), listOf(Color(0xFFC9A8EE)),
        listOf(Color(0xFF96DDB9)), listOf(Color(0xFFE0399A)), listOf(Color(0xFF3456C8)),
        listOf(Color(0xFFE9D3A0)),
        listOf(Color(0xFFE5484D), Color(0xFFF5A524), Color(0xFFF2D94E), Color(0xFF46B36B), Color(0xFF3E86C6), Color(0xFF9B6BD3)),
    )

    /** Un color de luces por paquete, del día 8 al 24; el 24 son luces de colores. */
    private val lights = listOf(
        listOf(Color(0xFFFFE3A3)), listOf(Color(0xFFFF4D5E)), listOf(Color(0xFF4CDB6E)),
        listOf(Color(0xFF4D8DFF)), listOf(Color(0xFFFFD93D)), listOf(Color(0xFFFF7EC3)),
        listOf(Color(0xFFFF9A3C)), listOf(Color(0xFFB07CFF)), listOf(Color(0xFF9FE8FF)),
        listOf(Color(0xFFB8F04A)), listOf(Color(0xFFFF7F6B)), listOf(Color(0xFFEAF4FF)),
        listOf(Color(0xFFF04FD8)), listOf(Color(0xFFFFB627)), listOf(Color(0xFF3DE0C8)),
        listOf(Color(0xFFCDB6FF)),
        listOf(Color(0xFFFF4D5E), Color(0xFF4CDB6E), Color(0xFF4D8DFF), Color(0xFFFFD93D), Color(0xFFFF7EC3)),
    )

    fun garland(colorDay: Int): List<Color> = garlands[(colorDay - FIRST_TREE_DAY).coerceIn(garlands.indices)]

    fun lights(colorDay: Int): List<Color> = lights[(colorDay - FIRST_TREE_DAY).coerceIn(lights.indices)]
}

// ---------------------------------------------------------------- 4. Easter eggs

/** Colores de los personajes de los easter eggs; son los mismos en modo claro y oscuro. */
object EggPalette {
    val ink = Color(0xFF3B2F33)
    val white = Color(0xFFFFFBF5)
    val pupil = Color(0xFF1C1A1F)
    val nose = Color(0xFFE79AA6)
    val innerEar = Color(0xFFF2B8C2)
    val blush = Color(0x66F28C9B)

    val pistacho = Color(0xFF2A2630)
    val pistachoShade = Color(0xFF1B1820)
    val pistachoEye = Color(0xFFA9CF54)
    val almendra = Color(0xFFE8893A)
    val almendraShade = Color(0xFFC96F25)
    val catEye = Color(0xFFF2C94C)
    val gray = Color(0xFF9C9A9E)
    val grayShade = Color(0xFF7E7C81)
    val grayLight = Color(0xFFD4D2D6)
    val uiiai = Color(0xFFB7B4B0)
    val uiiaiShade = Color(0xFF8F8B87)
    val uiiaiEye = Color(0xFF8DB7C9)
    val mouth = Color(0xFF6B2B36)
    val tongue = Color(0xFFE77F8E)

    val pigeonBody = Color(0xFF9AA3AD)
    val pigeonShade = Color(0xFF7D8792)
    val pigeonBar = Color(0xFF4E5560)
    val pigeonNeckGreen = Color(0xFF4F9C86)
    val pigeonNeckPurple = Color(0xFF8A6AA8)
    val pigeonEye = Color(0xFFE9853A)
    val beak = Color(0xFF3F3F44)
    val cere = Color(0xFFEDE7DF)
    val legs = Color(0xFFD9867F)

    val cable = Color(0xFF3B3F45)
    val cableShine = Color(0xFF6A707A)
    val copper = Color(0xFFC77B45)
    val copperShine = Color(0xFFF0B07C)
    val spark = Color(0xFFFFD84D)
    val flash = Color(0xFFFFFFFF)

    /** Marco del celular de la mini pantalla de Encontrados. */
    val phoneBezel = Color(0xFF23282B)
    val phoneBezelEdge = Color(0xFF3A4246)
    val phoneScrim = Color(0xCC111518)

    val roma = Color(0xFFCFA57E)
    val romaShade = Color(0xFFB0875F)
    val romaLight = Color(0xFFEBD3B8)
    val horn = Color(0xFF8E8172)
    val hoof = Color(0xFF4F463E)
    val goatEye = Color(0xFFD9A441)
    val hay = Color(0xFFE2BE5A)
    val hayDark = Color(0xFFB89236)
    val twine = Color(0xFF8C5A2B)

    val roach = Color(0xFF7A4A2A)
    val roachShade = Color(0xFF55321B)
    val roachShine = Color(0xFFA77550)

    val bowl = Color(0xFFC94B5B)
    val bowlShade = Color(0xFF9E3746)
    val kibble = Color(0xFF9B6A3F)
    val kibbleShade = Color(0xFF7A5130)

    val skin = Color(0xFFF2C9A7)
    val hairGray = Color(0xFFD8D6DC)
    val hairShade = Color(0xFFB4B1BA)
    val cardigan = Color(0xFFA98CC8)
    val cardiganShade = Color(0xFF8B6EAE)
    val skirt = Color(0xFF5E6E8C)
    val stocking = Color(0xFFE4CDBD)
    val shoe = Color(0xFF4A3B36)
    val cane = Color(0xFF8A5A33)
    val glasses = Color(0xFF6B5B4E)

    val alexaWhite = Color(0xFFFBFBFA)
    val alexaShade = Color(0xFFD9DADD)
    val alexaFabric = Color(0xFFE6E7EA)
    val alexaRingOff = Color(0xFFC4C6CB)
    val alexaBlue = Color(0xFF34C3F0)
    val alexaBlueLight = Color(0xFFB5ECFF)
    val rain = Color(0xAA8FB8DE)
    val rainTint = Color(0x228FA9C7)

    val rock = Color(0xFF9A948C)
    val rockShade = Color(0xFF77716A)
    val rockLight = Color(0xFFC2BCB3)
    val owl = Color(0xFF6CC04A)
    val owlShade = Color(0xFF4E9A33)
    val owlBelly = Color(0xFFB9E59A)
    val owlBrow = Color(0xFF2F5E1F)
    val owlBeak = Color(0xFFF5A623)
    val orange = Color(0xFFF7941D)
    val orangeShade = Color(0xFFD9730B)
    val orangeShine = Color(0xFFFFC56B)
    val leaf = Color(0xFF4F9A3C)
    val fly = Color(0xFF3A3D44)
    val flyShade = Color(0xFF24262B)
    val flyWing = Color(0x99D9EEF7)

    val apple = Color(0xFFB8161A)
    val appleShade = Color(0xFF8C1113)
    val appleShine = Color(0xFFF7D9C4)
    val stem = Color(0xFF51352A)
    val soap = Color(0xFFFFD5DF)
    val soapShade = Color(0xFFE8B5C4)
    val bubble = Color(0xCCD6ECF7)
    val bubbleRim = Color(0xFF8FC3E3)

    val heart = Color(0xFFE0566B)
    val party = listOf(
        Color(0xFFFFB3C7),
        Color(0xFFFFD98F),
        Color(0xFFB8E6B0),
        Color(0xFFA7D3F5),
        Color(0xFFD3B8F5),
    )

    /** Luces de boliche del parlante de Pedro. */
    val disco = listOf(
        Color(0xFFFF2E93),
        Color(0xFF00E5FF),
        Color(0xFFFFE600),
        Color(0xFF7CFF4F),
        Color(0xFF9D4DFF),
        Color(0xFFFF7A1A),
    )
    val discoDark = Color(0x8C0D0221)

    val pianoBody = Color(0xFF2B1D1A)
    val pianoBodyShine = Color(0xFF5A3C33)
    val pianoFelt = Color(0xFFA3283A)
    val pianoWhite = Color(0xFFFFFDF7)
    val pianoWhitePressed = Color(0xFFE6DCCB)
    val pianoBlack = Color(0xFF1A1718)
    val pianoBlackPressed = Color(0xFF4A4245)
    val pianoGap = Color(0xFF8B8178)
    val pianoNext = Color(0xFF6CCB5F)
    val pianoNextPressed = Color(0xFF3F9A3A)
    val pianoNextInk = Color(0xFF1E4A1B)
    val note = Color(0xFFE85A8A)

    val grass = Color(0xFF6DB34A)

    val seed = Color(0xFFF2DC8C)
    val seedShade = Color(0xFFC9A94F)

    /** Luz melancólica de Onini: celestes y azules que se van mezclando. */
    val moodLight = listOf(Color(0xFF9ED8FF), Color(0xFF5FA8F0), Color(0xFF3566C9), Color(0xFF7FC4F5))
    val moodTint = Color(0x1C2A5BB8)
}

// ---------------------------------------------------------------- 5. Minijuegos de las pistas

/** Colores de los minijuegos y sus ilustraciones; son los mismos en modo claro y oscuro. */
object GamePalette {
    val ink = Color(0xFF2B2A33)
    val snow = Color(0xFFFDFDFB)
    val snowShade = Color(0xFFD9E3EA)
    val puddle = Color(0xFFB9D7E8)
    val puddleShine = Color(0xFFE4F1F8)
    val carrot = Color(0xFFEE8434)
    val coal = Color(0xFF34313A)
    val twig = Color(0xFF7A5536)
    val hat = Color(0xFF2E2B33)
    val hatBand = Color(0xFFB8303F)
    val scarf = Color(0xFFC83A4A)
    val scarfStripe = Color(0xFFF2D27A)
    val cheek = Color(0x55F28C9B)

    val night = Color(0xFF1E3350)
    val nightLow = Color(0xFF2F4E72)
    val moon = Color(0xFFF6E7B4)
    val star = Color(0xFFFFE08A)
    val hill = Color(0xFFEFF4F6)
    val hillShade = Color(0xFFCFDCE4)
    val pine = Color(0xFF2F6B4F)
    val pineDark = Color(0xFF1F4E39)
    val trunk = Color(0xFF6B4A33)
    val bulbRed = Color(0xFFE2475A)
    val bulbGold = Color(0xFFF3C14B)
    val bulbBlue = Color(0xFF6DB7E8)
    val giftRed = Color(0xFFC63A48)
    val giftGreen = Color(0xFF3F8A62)
    val ribbon = Color(0xFFF2D27A)
    val window = Color(0xFFFFD27A)
    val house = Color(0xFFB4553E)
    val roof = Color(0xFF6E2E2A)

    val catBlack = Color(0xFF2A2630)
    val catBlackEye = Color(0xFFA9CF54)
    val catOrange = Color(0xFFE8893A)
    val catWhite = Color(0xFFFFFBF5)
    val catNose = Color(0xFFE79AA6)

    val heart = Color(0xFFE2475A)
    val mateGourd = Color(0xFFB8733F)
    val mateHerb = Color(0xFF7FA34A)
    val bombilla = Color(0xFFC9CDD3)
    val hay = Color(0xFFE6C36A)
    val hayShade = Color(0xFFC79F43)
    val bell = Color(0xFFE9B84A)

    /** Los cuatro botones del Simón: pino, arándano, dorado y cielo. */
    val simon = listOf(Color(0xFF2F7A57), Color(0xFFC23B4C), Color(0xFFE0A93A), Color(0xFF3E86C6))
    val simonLit = listOf(Color(0xFF7BD3A6), Color(0xFFFF8A98), Color(0xFFFFE08A), Color(0xFF9FD3FF))

    /** Un color por par en Conectar pares. */
    val connect = listOf(Color(0xFFC23B4C), Color(0xFF2F7A57), Color(0xFF3E86C6), Color(0xFFE0A93A))

    val cardBack = Color(0xFFA3303F)
    val cardBackPattern = Color(0x33FFFFFF)
    val cardFace = Color(0xFFFFFBF5)
}

// ---------------------------------------------------------------- 6. Juego del 16

/** Menú del juego del 16 (y fondo de noche de la máquina). */
object GameMenuColors {
    val nightTop = Color(0xFF16243A)
    val nightBottom = Color(0xFF2B4058)
    val snow = Color(0xFFF3F6FA)
    val snowSoft = Color(0xB3F3F6FA)
    val lockedBox = Color(0xFF34465E)
    val lockedInk = Color(0xFF9AAABF)
    /** Contorno de las cajitas, como el de los dibujos del mapa. */
    val boxEdge = Color(0xFF3B2F2B)

    /** Sombra de arriba, para que el título se lea sobre la nieve. */
    val titleShade = Color(0xD916243A)
    val freshGlow = Color(0xFFFFD66B)
}

/** Colores del juego del 16 (objetos provisorios, controles y carteles); iguales en claro y oscuro. */
object PlatformerColors {
    val ink = Color(0xFF2A211C)
    val sky = Color(0xFFCFE6F3)
    /** Bruma sobre el fondo del depósito: lleno de cajas, si no, se confunde con las que se empujan. */
    val warehouseHaze = Color(0x55F4F0E8)
    /** Fondo de los pozos del patio: sin esto se veía el cielo o el pueblo abajo del piso. */
    val yardPit = Color(0xFF4E6478)

    val wood = Color(0xFFB07A48)
    val woodDark = Color(0xFF7E5230)
    val woodLight = Color(0xFFD29C63)
    val cardboard = Color(0xFFD9B27C)
    val cardboardDark = Color(0xFFB88C55)
    val tape = Color(0xFFD8423F)
    val bow = Color(0xFFD8323C)
    val bowDark = Color(0xFFA51F2A)
    val glow = Color(0xFFFFD66B)

    val metal = Color(0xFF6E7378)
    val metalDark = Color(0xFF474B50)
    val metalLight = Color(0xFFB8BEC4)
    val red = Color(0xFFE04848)
    val blue = Color(0xFF3F86E0)
    val yellow = Color(0xFFF2C230)
    val lampOff = Color(0xFFE9E6DF)

    val fluff = Color(0xFF9C9690)
    val fluffLight = Color(0xFFC9C3BC)
    val fluffDark = Color(0xFF6F6963)
    val eye = Color(0xFFFFFFFF)
    val star = Color(0xFFFFD34D)

    val coin = Color(0xFFF5C243)
    val coinEmpty = Color(0x66FFFFFF)

    val heart = Color(0xFFE5404F)
    val heartEmpty = Color(0x66FFFFFF)
    val lanternFlame = Color(0xFFFFB347)

    val controlFill = Color(0x55FFFFFF)
    val controlPressed = Color(0x99FFFFFF)
    val controlEdge = Color(0xAA2A211C)
    val scrim = Color(0x99000000)
}

/** Máquina de monedas: un mueble de feria rojo con borde dorado y tablero de papel. */
object MachineColors {
    val cabinet = Color(0xFFA32A35)
    val cabinetDark = Color(0xFF6E1822)
    val rim = Color(0xFFE9B949)
    val boardTop = Color(0xFFF7EEDC)
    val boardBottom = Color(0xFFEADBBE)
    val peg = Color(0xFFD9A63A)
    val pegShine = Color(0xFFFFF1C2)
    val pegShade = Color(0x33000000)
    val slotWall = Color(0xFF8A5A2B)
    val slotFloor = Color(0xFFDCC9A3)
    val slotGlow = Color(0x99FFD66B)
    val rail = Color(0xFF4A2A14)
    val card = Color(0xFFF3EAD8)
    val cardInk = Color(0xFF6E1822)
}

/** Colores de la casa del juego del 16: paredes, pisos dibujados mientras no haya texturas y marcas de la cuadrícula. */
object HouseColors {
    /** Alrededor de la casita. */
    val backdrop = Color(0xFF2B2A3D)
    val frame = Color(0xFFF3E6D8)
    val frameShade = Color(0xFFD9C3AE)
    val slab = Color(0xFF8C6A55)

    val bedroomWall = Color(0xFFF6D6DE)
    val bedroomStripe = Color(0xFFEFC3CF)
    val livingWall = Color(0xFFF7E6B5)
    val livingDot = Color(0xFFEBD08E)
    val studyWall = Color(0xFFCFE3D0)
    val studyPanel = Color(0xFFB7D1B9)
    val bathroomWall = Color(0xFFCDEBEF)
    val bathroomGrout = Color(0xFFADD9E0)
    val skyTop = Color(0xFF9FD3F0)
    val skyBottom = Color(0xFFE3F3FA)
    val fence = Color(0xFFF5EFE6)
    val fenceShade = Color(0xFFD8CFC2)
    val baseboard = Color(0xFFFFFBF5)
    val baseboardShade = Color(0xFFD9CFC4)

    val woodLight = Color(0xFFE2B887)
    val woodLightSeam = Color(0xFFC99A66)
    val woodDark = Color(0xFFA0673F)
    val woodDarkSeam = Color(0xFF7E4E2E)
    val tileWhite = Color(0xFFF2F0EC)
    val tileGrout = Color(0xFFCFCAC2)
    val checkerLight = Color(0xFFF4F1EC)
    val checkerDark = Color(0xFF3B3B44)
    val carpetPink = Color(0xFFF2B9C6)
    val carpetFleck = Color(0xFFE6A0B2)
    val stone = Color(0xFFBDB8AE)
    val stoneAlt = Color(0xFFA9A398)
    val stoneJoint = Color(0xFF8C867C)
    val grass = Color(0xFF8CC46A)
    val grassBlade = Color(0xFF6FAA52)

    val gridLine = Color(0x29000000)
    val shadow = Color(0x30000000)
    val fits = Color(0x6658C46B)
    val blocked = Color(0x77E0525A)
    val selection = Color(0xFFFFF4D6)

    /** Ventanita de usar un mueble: blanca como el fondo de las hojas. */
    val popup = Color(0xFFFFFFFF)
    val popupInk = Color(0xFF3A2E2A)
    val popupScrim = Color(0xB31B1A28)

    val scrollTrack = Color(0x33000000)
    val scrollThumb = Color(0xCCFFF4D6)
}

/** Texto suelto sobre el velo oscuro de un diálogo: igual con cualquier tema. */
object OverlayColors {
    val onScrim = Color(0xFFF7F1E6)
}
