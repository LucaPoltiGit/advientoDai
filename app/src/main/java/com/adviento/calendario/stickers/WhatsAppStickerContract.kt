package com.adviento.calendario.stickers

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/** Nombres que WhatsApp espera en el ContentProvider y en el Intent para sumar un pack. */
object WhatsAppStickerContract {
    const val ACTION_ENABLE_STICKER_PACK = "com.whatsapp.intent.action.ENABLE_STICKER_PACK"
    const val EXTRA_PACK_ID = "sticker_pack_id"
    const val EXTRA_PACK_AUTHORITY = "sticker_pack_authority"
    const val EXTRA_PACK_NAME = "sticker_pack_name"

    const val METADATA = "metadata"
    const val STICKERS = "stickers"
    const val STICKERS_ASSET = "stickers_asset"

    const val PACK_IDENTIFIER = "sticker_pack_identifier"
    const val PACK_NAME = "sticker_pack_name"
    const val PACK_PUBLISHER = "sticker_pack_publisher"
    const val PACK_ICON = "sticker_pack_icon"
    const val ANDROID_STORE_LINK = "android_play_store_link"
    const val IOS_STORE_LINK = "ios_app_download_link"
    const val PUBLISHER_EMAIL = "sticker_pack_publisher_email"
    const val PUBLISHER_WEBSITE = "sticker_pack_publisher_website"
    const val PRIVACY_POLICY = "sticker_pack_privacy_policy_website"
    const val LICENSE_AGREEMENT = "sticker_pack_license_agreement_website"
    const val IMAGE_DATA_VERSION = "image_data_version"
    const val AVOID_CACHE = "whatsapp_will_not_cache_stickers"
    const val ANIMATED_PACK = "animated_sticker_pack"

    const val STICKER_FILE_NAME = "sticker_file_name"
    const val STICKER_EMOJI = "sticker_emoji"
    const val STICKER_ACCESSIBILITY_TEXT = "sticker_accessibility_text"

    private val WHATSAPP_PACKAGES = listOf("com.whatsapp", "com.whatsapp.w4b")

    fun authority(applicationId: String) = "$applicationId.stickercontentprovider"

    fun enablePackIntent(applicationId: String, packId: String, packName: String) =
        Intent(ACTION_ENABLE_STICKER_PACK)
            .putExtra(EXTRA_PACK_ID, packId)
            .putExtra(EXTRA_PACK_AUTHORITY, authority(applicationId))
            .putExtra(EXTRA_PACK_NAME, packName)

    fun isWhatsAppInstalled(context: Context): Boolean = WHATSAPP_PACKAGES.any { name ->
        try {
            context.packageManager.getPackageInfo(name, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}
