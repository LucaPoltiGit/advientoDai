package com.adviento.calendario.ui.screens.platformer.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.domain.platformer.PlatformerScene
import com.adviento.calendario.domain.platformer.Pose
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val MANIFEST = "game16/manifest.json"

/** Una tira de cuadros de un personaje. [centerX] es el centro del cuerpo dentro del cuadro, en px. */
class AnimArt(
    val bitmap: ImageBitmap,
    val frames: Int,
    val frameWidth: Int,
    val frameHeight: Int,
    val centerX: Float,
    val bottomPad: Float,
)

/** Todas las animaciones de un personaje. */
class CharacterArt(val anims: Map<Pose, AnimArt>) {
    val idle: AnimArt? get() = anims[Pose.Idle]
}

/** Pieza del escenario con su lugar en la hoja original (las piezas vienen alineadas entre sí). */
class TileArt(val bitmap: ImageBitmap, val x0: Int, val y0: Int, val x1: Int, val y1: Int) {
    val width get() = x1 - x0
    val height get() = y1 - y0
}

/**
 * Medidas de la hoja de bloques de un escenario, en px de la hoja: [tilePx] es un bloque; [walkY] la
 * altura que queda en la línea donde se camina; [fillTopY] la que queda arriba de cada celda de relleno;
 * [platY] la de la línea de las plataformas; [edgeOut] cuánto sale el borde del suelo de su celda.
 */
class SceneGeometry(val tilePx: Float, val walkY: Float, val fillTopY: Float, val platY: Float, val edgeOut: Float)

/**
 * Ladrillo que se apila (la chimenea de los techos), en px de su imagen: [ledge] es donde se para el
 * personaje; de [bodyTop] a [bodyBottom], el cuerpo que se repite hacia abajo; [left] y [right], sus costados.
 */
class BrickStack(val ledge: Int, val bodyTop: Int, val bodyBottom: Int, val left: Int, val right: Int)

/**
 * [farAtBottom]: el cielo se apoya abajo (su piso queda a la vista) en vez de arriba. [midBottomColor] es el
 * color de la última fila del fondo medio: con él se sigue hacia abajo, así no termina de golpe en los pozos.
 */
class SceneArt(
    val far: ImageBitmap?,
    val farAtBottom: Boolean,
    val mid: ImageBitmap?,
    val midBottomColor: Color?,
    val tiles: Map<String, TileArt>,
    val decorations: Map<String, ImageBitmap>,
    val geometry: SceneGeometry,
    val brickStack: BrickStack?,
)

/**
 * Tira de cuadros de un objeto (caja, botón, Pelusa…), todos del mismo tamaño. [box] es dónde está el
 * dibujo dentro del primer cuadro (izquierda, arriba, derecha, abajo, en px): con eso se ajusta a su celda.
 */
class StripArt(val bitmap: ImageBitmap, val frames: Int, val frameWidth: Int, val frameHeight: Int, val box: List<Int>) {
    val boxLeft get() = box[0]
    val boxTop get() = box[1]
    val boxWidth get() = (box[2] - box[0]).coerceAtLeast(1)
    val boxHeight get() = (box[3] - box[1]).coerceAtLeast(1)
}

@Serializable
private data class AnimEntry(
    val asset: String,
    val frames: Int,
    val frameWidth: Int,
    val frameHeight: Int,
    val centerX: Float,
    val bottomPad: Float,
)

@Serializable
private data class TileEntry(val asset: String, val x0: Int, val y0: Int, val x1: Int, val y1: Int)

@Serializable
private data class DecorEntry(val asset: String)

@Serializable
private data class BrickStackEntry(val ledge: Int, val bodyTop: Int, val bodyBottom: Int, val left: Int, val right: Int)

@Serializable
private data class SceneEntry(
    val tilePx: Float,
    val walkY: Float,
    val fillTopY: Float,
    val platY: Float,
    val edgeOut: Float,
    val far: String,
    val farAnchor: String = "top",
    val mid: String? = null,
    val tiles: Map<String, TileEntry>,
    val decor: Map<String, DecorEntry>,
    val brickStack: BrickStackEntry? = null,
)

@Serializable
private data class StripEntry(
    val asset: String,
    val frames: Int,
    val frameWidth: Int,
    val frameHeight: Int,
    val box: List<Int> = emptyList(),
)

@Serializable
private data class Manifest(
    val characters: Map<String, Map<String, AnimEntry>>,
    val scenes: Map<String, SceneEntry> = emptyMap(),
    val objects: Map<String, StripEntry> = emptyMap(),
)

private val json = Json { ignoreUnknownKeys = true }

private val poseKeys = mapOf(
    Pose.Idle to "idle", Pose.Walk to "walk", Pose.Jump to "jump", Pose.Attack to "attack",
    Pose.Hurt to "hurt", Pose.Win to "win", Pose.Push to "push", Pose.Wait to "wait",
)

private val PlatformerCharacter.key get() = name.lowercase()

private val PlatformerScene.key
    get() = when (this) {
        PlatformerScene.Yard -> "yard"
        PlatformerScene.Warehouse -> "warehouse"
        PlatformerScene.Rooftops -> "rooftops"
    }

/** Las imágenes del escenario, o `null` mientras cargan (o si no están: la de prueba las trae). */
@Composable
fun rememberSceneArt(scene: PlatformerScene): SceneArt? {
    val context = LocalContext.current
    val art by produceState<SceneArt?>(null, scene) { value = loadScene(context, scene) }
    return art
}

/** Las tiras de los objetos por nombre (`crate_wood`, `door`, `pelusa_walk`…); vacío mientras cargan. */
@Composable
fun rememberObjectArt(): Map<String, StripArt> {
    val context = LocalContext.current
    val art by produceState(emptyMap<String, StripArt>()) { value = loadObjects(context) }
    return art
}

/** Las tiras de [poses] de cada personaje de [characters]. */
@Composable
fun rememberCharacterArt(characters: List<PlatformerCharacter>, poses: Set<Pose>): Map<PlatformerCharacter, CharacterArt> {
    val context = LocalContext.current
    val art by produceState(emptyMap<PlatformerCharacter, CharacterArt>(), characters, poses) {
        value = loadCharacters(context, characters, poses)
    }
    return art
}

private suspend fun manifest(context: Context): Manifest? = withContext(Dispatchers.IO) {
    try {
        context.assets.open(MANIFEST).use { json.decodeFromString<Manifest>(it.readBytes().decodeToString()) }
    } catch (_: IOException) {
        null
    } catch (_: SerializationException) {
        null
    }
}

private fun bitmap(context: Context, asset: String): ImageBitmap? = rawBitmap(context, asset)?.asImageBitmap()

private fun rawBitmap(context: Context, asset: String): Bitmap? = try {
    context.assets.open(asset).use { BitmapFactory.decodeStream(it) }
} catch (_: IOException) {
    null
}

/** Promedio de los píxeles opacos de las últimas filas de [image] (`null` si son transparentes). */
private fun bottomColor(image: Bitmap): Color? {
    val rows = minOf(4, image.height)
    val pixels = IntArray(image.width * rows)
    image.getPixels(pixels, 0, image.width, 0, image.height - rows, image.width, rows)
    var r = 0L; var g = 0L; var b = 0L; var n = 0
    for (p in pixels) {
        if (android.graphics.Color.alpha(p) < 200) continue
        r += android.graphics.Color.red(p); g += android.graphics.Color.green(p); b += android.graphics.Color.blue(p); n++
    }
    if (n == 0) return null
    return Color((r / n).toInt(), (g / n).toInt(), (b / n).toInt())
}

private suspend fun loadScene(context: Context, scene: PlatformerScene): SceneArt? {
    val entry = manifest(context)?.scenes?.get(scene.key) ?: return null
    return withContext(Dispatchers.IO) {
        val mid = entry.mid?.let { rawBitmap(context, it) }
        SceneArt(
            far = bitmap(context, entry.far),
            farAtBottom = entry.farAnchor == "bottom",
            mid = mid?.asImageBitmap(),
            midBottomColor = mid?.let(::bottomColor),
            tiles = entry.tiles.mapNotNull { (name, t) ->
                bitmap(context, t.asset)?.let { name to TileArt(it, t.x0, t.y0, t.x1, t.y1) }
            }.toMap(),
            decorations = entry.decor.mapNotNull { (name, d) -> bitmap(context, d.asset)?.let { name to it } }.toMap(),
            geometry = SceneGeometry(entry.tilePx, entry.walkY, entry.fillTopY, entry.platY, entry.edgeOut),
            brickStack = entry.brickStack?.let { BrickStack(it.ledge, it.bodyTop, it.bodyBottom, it.left, it.right) },
        )
    }
}

private suspend fun loadObjects(context: Context): Map<String, StripArt> {
    val objects = manifest(context)?.objects ?: return emptyMap()
    return withContext(Dispatchers.IO) {
        objects.mapNotNull { (name, o) ->
            val box = o.box.takeIf { it.size == 4 } ?: listOf(0, 0, o.frameWidth, o.frameHeight)
            bitmap(context, o.asset)?.let { name to StripArt(it, o.frames, o.frameWidth, o.frameHeight, box) }
        }.toMap()
    }
}

private suspend fun loadCharacters(
    context: Context,
    characters: List<PlatformerCharacter>,
    poses: Set<Pose>,
): Map<PlatformerCharacter, CharacterArt> {
    val manifest = manifest(context) ?: return emptyMap()
    return withContext(Dispatchers.IO) {
        characters.associateWith { character ->
            val entries = manifest.characters[character.key].orEmpty()
            CharacterArt(
                poses.mapNotNull { pose ->
                    val entry = entries[poseKeys.getValue(pose)] ?: return@mapNotNull null
                    val image = bitmap(context, entry.asset) ?: return@mapNotNull null
                    pose to AnimArt(image, entry.frames, entry.frameWidth, entry.frameHeight, entry.centerX, entry.bottomPad)
                }.toMap(),
            )
        }
    }
}
