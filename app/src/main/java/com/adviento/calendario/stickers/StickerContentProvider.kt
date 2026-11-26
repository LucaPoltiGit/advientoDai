package com.adviento.calendario.stickers

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.content.res.AssetFileDescriptor
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.adviento.calendario.AdvientoApp
import com.adviento.calendario.BuildConfig
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.stickers.WhatsAppStickerContract as Contract
import java.io.FileNotFoundException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Expone a WhatsApp los packs acumulados. WhatsApp lo consulta desde su proceso,
 * en un hilo de binder, por eso la lectura bloqueante es aceptable acá.
 */
class StickerContentProvider : ContentProvider() {

    private val authority = Contract.authority(BuildConfig.APPLICATION_ID)
    private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(authority, Contract.METADATA, ALL_PACKS)
        addURI(authority, "${Contract.METADATA}/*", ONE_PACK)
        addURI(authority, "${Contract.STICKERS}/*", PACK_STICKERS)
        addURI(authority, "${Contract.STICKERS_ASSET}/*/*", PACK_FILE)
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor = when (matcher.match(uri)) {
        ALL_PACKS -> metadataCursor(packs())
        ONE_PACK -> metadataCursor(packs().filter { it.id == uri.lastPathSegment })
        PACK_STICKERS -> stickersCursor(packs().firstOrNull { it.id == uri.lastPathSegment })
        else -> throw IllegalArgumentException("URI desconocida: $uri")
    }

    override fun openAssetFile(uri: Uri, mode: String): AssetFileDescriptor {
        if (matcher.match(uri) != PACK_FILE) throw FileNotFoundException("URI desconocida: $uri")
        val segments = uri.pathSegments
        val pack = packs().firstOrNull { it.id == segments[1] } ?: throw FileNotFoundException("Pack inexistente")
        val fileName = segments[2]
        val asset = when (fileName) {
            pack.trayFileName -> pack.trayIcon
            else -> pack.stickers.firstOrNull { it.fileName == fileName }?.asset
        } ?: throw FileNotFoundException("Archivo inexistente: $fileName")
        val context = context ?: throw FileNotFoundException("Sin contexto")
        return context.assets.openFd(asset)
    }

    override fun getType(uri: Uri): String = when (matcher.match(uri)) {
        ALL_PACKS -> "vnd.android.cursor.dir/vnd.$authority.${Contract.METADATA}"
        ONE_PACK -> "vnd.android.cursor.item/vnd.$authority.${Contract.METADATA}"
        PACK_STICKERS -> "vnd.android.cursor.dir/vnd.$authority.${Contract.STICKERS}"
        PACK_FILE -> if (uri.lastPathSegment.orEmpty().endsWith(".png")) "image/png" else "image/webp"
        else -> throw IllegalArgumentException("URI desconocida: $uri")
    }

    private fun packs(): List<StickerPackDefinition> {
        val app = context?.applicationContext as? AdvientoApp ?: return emptyList()
        val container = app.container
        return runBlocking {
            when (val content = container.contentRepository.load()) {
                is ContentResult.Ready ->
                    buildStickerPacks(content.calendar, container.calendar.progressRepository.progress.first())
                is ContentResult.Invalid -> emptyList()
            }
        }
    }

    private fun metadataCursor(packs: List<StickerPackDefinition>): Cursor {
        val cursor = MatrixCursor(
            arrayOf(
                Contract.PACK_IDENTIFIER, Contract.PACK_NAME, Contract.PACK_PUBLISHER, Contract.PACK_ICON,
                Contract.ANDROID_STORE_LINK, Contract.IOS_STORE_LINK, Contract.PUBLISHER_EMAIL,
                Contract.PUBLISHER_WEBSITE, Contract.PRIVACY_POLICY, Contract.LICENSE_AGREEMENT,
                Contract.IMAGE_DATA_VERSION, Contract.AVOID_CACHE, Contract.ANIMATED_PACK,
            ),
        )
        packs.forEach { pack ->
            cursor.addRow(
                arrayOf<Any>(
                    pack.id, pack.name, pack.publisher, pack.trayFileName,
                    "", "", "", "", "", "",
                    pack.imageDataVersion, 0, 0,
                ),
            )
        }
        return cursor
    }

    private fun stickersCursor(pack: StickerPackDefinition?): Cursor {
        val cursor = MatrixCursor(
            arrayOf(Contract.STICKER_FILE_NAME, Contract.STICKER_EMOJI, Contract.STICKER_ACCESSIBILITY_TEXT),
        )
        pack?.stickers?.forEach { cursor.addRow(arrayOf<Any>(it.fileName, it.emojis.joinToString(","), it.description)) }
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = throw UnsupportedOperationException()

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException()

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException()

    private companion object {
        const val ALL_PACKS = 1
        const val ONE_PACK = 2
        const val PACK_STICKERS = 3
        const val PACK_FILE = 4
    }
}
