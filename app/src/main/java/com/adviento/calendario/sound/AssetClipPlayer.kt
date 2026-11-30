package com.adviento.calendario.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Reproduce los mp3 de `assets/audios/`. Si falta el archivo o el sonido está apagado, devuelve una sesión muda. */
class AssetClipPlayer(
    context: Context,
    private val isSoundEnabled: suspend () -> Boolean,
    private val onMissing: (EggClip) -> Unit,
    private val ioDispatcher: CoroutineDispatcher,
) : ClipPlayer {
    private val assets = context.applicationContext.assets

    override suspend fun start(clip: EggClip): ClipSession {
        if (!isSoundEnabled()) return SilentClipSession(clip.fallbackMillis)
        val player = withContext(ioDispatcher) {
            try {
                assets.openFd("audios/${clip.file}").use { file ->
                    MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build(),
                        )
                        setDataSource(file.fileDescriptor, file.startOffset, file.length)
                        prepare()
                    }
                }
            } catch (_: IOException) {
                null
            }
        }
        if (player == null) {
            onMissing(clip)
            return SilentClipSession(clip.fallbackMillis)
        }
        return MediaPlayerSession(player, clip.startMillis)
    }

    private class MediaPlayerSession(private val player: MediaPlayer, startMillis: Int) : ClipSession {
        private val ended = CompletableDeferred<Unit>()
        override val durationMillis: Long = (player.duration.toLong() - startMillis).coerceAtLeast(1)

        init {
            player.setOnCompletionListener { stop() }
            if (startMillis > 0) {
                player.setOnSeekCompleteListener { if (!ended.isCompleted) it.start() }
                player.seekTo(startMillis.toLong(), MediaPlayer.SEEK_CLOSEST)
            } else {
                player.start()
            }
        }

        override suspend fun awaitEnd() = ended.await()

        override fun stop() {
            if (ended.isCompleted) return
            player.release()
            ended.complete(Unit)
        }
    }
}
