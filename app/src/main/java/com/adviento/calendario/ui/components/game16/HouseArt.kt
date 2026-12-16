package com.adviento.calendario.ui.components.game16

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.RoomId
import java.io.FileNotFoundException
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val TAG = "HouseArt"
private const val MANIFEST = "house/manifest.json"

@Serializable
private class HouseManifest(val furniture: Map<String, Map<String, ViewEntry>> = emptyMap())

@Serializable
private class ViewEntry(val width: Int, val height: Int)

private val manifestJson = Json { ignoreUnknownKeys = true }

/** Una vista de un mueble: `house/furniture/<key>_<vista>.webp` (la arma `scripts/preparar_casa.py`). */
data class FurnitureView(val kind: FurnitureKind, val facing: Facing)

private fun FurnitureView.asset() = "house/furniture/${kind.key}_${facing.name.lowercase()}.webp"

/**
 * Imágenes de la casa, cargadas a medida que hacen falta (son unas 100 vistas: todas juntas ocupan
 * mucha memoria). Lo que falta queda como `null` y se dibuja de reemplazo.
 */
class HouseArt internal constructor(
    private val furniture: Map<FurnitureView, ImageBitmap?>,
    private val floors: Map<FloorStyle, ImageBitmap?>,
    private val walls: Map<RoomId, ImageBitmap?>,
    private val frontWidths: Map<FurnitureKind, Int>,
    /** El arbolito decorado: no es un archivo, lo dibuja la app. */
    private val tree: ImageBitmap? = null,
) {
    /**
     * Ancho en px del dibujo de frente: da la escala de todas las vistas del mueble (las hojas están a la
     * misma escala), así al girarlo no cambia de tamaño.
     */
    fun frontWidth(kind: FurnitureKind): Int? =
        if (kind == FurnitureKind.ChristmasTree) tree?.width else frontWidths[kind]

    fun furniture(kind: FurnitureKind, facing: Facing): ImageBitmap? =
        if (kind == FurnitureKind.ChristmasTree) tree else furniture[FurnitureView(kind, facing)]

    /** Textura de una celda de piso (`house/floors/<key>.webp`), si ya se subió. */
    fun floor(style: FloorStyle): ImageBitmap? = floors[style]

    /** Patrón de la pared de un ambiente (`house/walls/<key>.webp`), si ya se subió. */
    fun wall(room: RoomId): ImageBitmap? = walls[room]
}

/** [tree]: el arbolito decorado (`rememberDecoratedTree`), para el mueble que lo muestra. */
@Composable
fun rememberHouseArt(views: Set<FurnitureView>, tree: ImageBitmap? = null): HouseArt {
    val context = LocalContext.current.applicationContext
    val furniture = remember { mutableStateMapOf<FurnitureView, ImageBitmap?>() }
    val floors = remember { mutableStateMapOf<FloorStyle, ImageBitmap?>() }
    val walls = remember { mutableStateMapOf<RoomId, ImageBitmap?>() }
    val frontWidths = remember { mutableStateMapOf<FurnitureKind, Int>() }
    LaunchedEffect(Unit) { frontWidths.putAll(loadFrontWidths(context)) }
    LaunchedEffect(views) {
        for (view in views) {
            if (view !in furniture && view.kind != FurnitureKind.ChristmasTree) furniture[view] = loadImage(context, view.asset())
        }
    }
    LaunchedEffect(Unit) {
        for (style in FloorStyle.entries) floors[style] = loadImage(context, "house/floors/${style.key}.webp")
        for (room in RoomId.entries) if (!room.outdoor) walls[room] = loadImage(context, "house/walls/${room.key}.webp")
    }
    return HouseArt(furniture, floors, walls, frontWidths, tree)
}

private suspend fun loadFrontWidths(context: Context): Map<FurnitureKind, Int> = withContext(Dispatchers.IO) {
    try {
        val text = context.assets.open(MANIFEST).bufferedReader().use { it.readText() }
        val manifest = manifestJson.decodeFromString(HouseManifest.serializer(), text)
        FurnitureKind.entries.mapNotNull { kind -> manifest.furniture[kind.key]?.get("front")?.let { kind to it.width } }.toMap()
    } catch (e: FileNotFoundException) {
        emptyMap()
    } catch (e: IOException) {
        Log.w(TAG, "No se pudo leer $MANIFEST", e)
        emptyMap()
    } catch (e: SerializationException) {
        Log.w(TAG, "$MANIFEST ilegible", e)
        emptyMap()
    }
}

private suspend fun loadImage(context: Context, path: String): ImageBitmap? = withContext(Dispatchers.IO) {
    try {
        context.assets.open(path).use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
    } catch (e: FileNotFoundException) {
        null
    } catch (e: IOException) {
        Log.w(TAG, "No se pudo leer $path", e)
        null
    }
}
