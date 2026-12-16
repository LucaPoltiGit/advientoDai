package com.adviento.calendario.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import com.adviento.calendario.domain.game16.GameMusic
import com.adviento.calendario.domain.game16.GameSound
import com.adviento.calendario.domain.game16.GameSounds
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "GameSoundPlayer"
private const val FOLDER = "audios/juego16"
private const val MAX_STREAMS = 8

/** Reemplazos sintetizados mientras no esté el archivo (los que no figuran quedan mudos). */
private val fallbacks = mapOf(
    GameSound.Coin to SoundEffect.VoucherPop3,
    GameSound.Checkpoint to SoundEffect.HintSolved,
    GameSound.FragileBreak to SoundEffect.BoxOpened,
    GameSound.ButtonPress to SoundEffect.RouletteTick,
    GameSound.Hurt to SoundEffect.WrongCode,
    GameSound.LevelWon to SoundEffect.RouletteWin,
    GameSound.EnemyStunned to SoundEffect.Boing,
    GameSound.Hit to SoundEffect.LockedKnock,
    GameSound.FurniturePlace to SoundEffect.Stamp,
    GameSound.FurnitureStore to SoundEffect.VoucherPop1,
    GameSound.ResidentSelect to SoundEffect.VoucherPop2,
    GameSound.CantReach to SoundEffect.Miss,
    GameSound.UseGeneric to SoundEffect.VoucherPop1,
    GameSound.UseEat to SoundEffect.VoucherPop2,
    GameSound.CoinInsert to SoundEffect.RouletteTick,
    GameSound.Peg to SoundEffect.Tone4,
    GameSound.SlotHit to SoundEffect.Match,
    GameSound.FurnitureWon to SoundEffect.CodeRevealed,
    GameSound.MenuTap to SoundEffect.RouletteTick,
    GameSound.LevelUnlocked to SoundEffect.HintSolved,
)

/**
 * Efectos del juego del 16 desde `assets/audios/juego16/` (cortos, varios a la vez, con [SoundPool]) y
 * la música de fondo en bucle. Respetan el silencio de la app; sin archivo suena el reemplazo
 * sintetizado de [fallbacks] o nada.
 */
class GameSoundPlayer(
    context: Context,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher,
    soundEnabled: Flow<Boolean>,
    private val synth: SoundEffects,
) : GameSounds {
    private val appContext = context.applicationContext
    private val pool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    /** Ids de cada sonido en [pool], ya cargados (uno por variante). */
    private val loaded = ConcurrentHashMap<GameSound, List<Int>>()

    /** El que se repite y en qué canal de [pool] suena. */
    private var looping: GameSound? = null
    private var loopStream = 0

    /** Archivo de cada nombre (sin extensión) que hay en la carpeta. */
    @Volatile
    private var files: Map<String, String> = emptyMap()

    @Volatile
    private var enabled = true

    /** Se completa cuando ya se sabe qué archivos hay. */
    private val listed = CompletableDeferred<Unit>()

    /** La música se maneja siempre desde el hilo principal. */
    private val main = CoroutineScope(scope.coroutineContext + Dispatchers.Main.immediate)

    private var music: MediaPlayer? = null
    private var musicJob: Job? = null
    private var currentMusic: GameMusic? = null

    init {
        main.launch {
            soundEnabled.collect { on ->
                enabled = on
                if (!on) loop(null)
                if (!on) stopMusic() else if (music == null) resumeMusic()
            }
        }
        scope.launch(io) {
            files = try {
                appContext.assets.list(FOLDER).orEmpty().associateBy { it.substringBeforeLast('.') }
            } catch (e: IOException) {
                Log.w(TAG, "No se pudo listar $FOLDER", e)
                emptyMap()
            }
            listed.complete(Unit)
            val pending = ConcurrentHashMap<Int, GameSound>()
            pool.setOnLoadCompleteListener { _, id, status -> pending.remove(id)?.let { if (status == 0) loaded[it] = loaded[it].orEmpty() + id } }
            for (sound in GameSound.entries) {
                for (file in listOfNotNull(files[sound.file], files["${sound.file}_2"], files["${sound.file}_3"])) {
                    try {
                        appContext.assets.openFd("$FOLDER/$file").use { pending[pool.load(it, 1)] = sound }
                    } catch (e: IOException) {
                        Log.w(TAG, "No se pudo cargar $file", e)
                    }
                }
            }
        }
    }

    override fun play(sound: GameSound) {
        if (!enabled) return
        val id = loaded[sound]?.random()
        when {
            id != null -> pool.play(id, 1f, 1f, 1, 0, 1f)
            sound.file !in files -> fallbacks[sound]?.let(synth::play)
            // El archivo está pero todavía carga: este no suena.
        }
    }

    override fun loop(sound: GameSound?) {
        val wanted = sound.takeIf { enabled }
        if (wanted == looping) return
        if (looping != null) pool.stop(loopStream)
        looping = null
        // Si todavía no cargó, no suena: se intenta de nuevo cuando lo vuelvan a pedir.
        val id = loaded[wanted ?: return]?.firstOrNull() ?: return
        loopStream = pool.play(id, 1f, 1f, 1, -1, 1f)
        looping = wanted
    }

    /** Pone [track] en bucle (si ya sonaba, sigue). `null` la apaga. */
    fun playMusic(track: GameMusic?) {
        if (track == currentMusic && music != null) return
        stopMusic()
        currentMusic = track
        if (track == null || !enabled) return
        musicJob = main.launch {
            listed.await()
            val file = files[track.file] ?: return@launch
            val player = withContext(io) {
                try {
                    appContext.assets.openFd("$FOLDER/$file").use { fd ->
                        MediaPlayer().apply {
                            setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_GAME)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                    .build(),
                            )
                            setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                            isLooping = true
                            setVolume(MUSIC_VOLUME, MUSIC_VOLUME)
                            prepare()
                        }
                    }
                } catch (e: IOException) {
                    Log.w(TAG, "No se pudo abrir $file", e)
                    null
                }
            } ?: return@launch
            if (currentMusic != track) {
                player.release()
                return@launch
            }
            music = player
            player.start()
        }
    }

    /** Para la música (al salir del juego o al ir al fondo). */
    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        music?.release()
        music = null
    }

    /** Vuelve a poner la última música (al volver de fondo o al prender el sonido). */
    fun resumeMusic() {
        val track = currentMusic ?: return
        currentMusic = null
        playMusic(track)
    }

    /** Al salir del juego: apaga la música y se olvida de cuál era. */
    fun leave() {
        stopMusic()
        currentMusic = null
    }

    private companion object {
        const val MUSIC_VOLUME = 0.45f
    }
}
