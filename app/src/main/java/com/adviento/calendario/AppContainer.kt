package com.adviento.calendario

import com.adviento.calendario.core.constants.FORCE_UNLOCK_GAME
import com.adviento.calendario.domain.game16.GameRules
import android.content.Context
import com.adviento.calendario.core.constants.CALENDAR_ASSET
import com.adviento.calendario.core.constants.CALENDAR_YEAR
import com.adviento.calendario.core.constants.FORCE_UNLOCK_TREE_TAB
import com.adviento.calendario.core.constants.TESTER_TREE_STATE_FILE
import com.adviento.calendario.core.constants.TREE_STATE_FILE
import com.adviento.calendario.data.progress.treeDataStore
import com.adviento.calendario.data.tree.DataStoreTreeRepository
import com.adviento.calendario.data.tree.SwitchingTreeRepository
import com.adviento.calendario.core.constants.GAME_PROGRESS_FILE
import com.adviento.calendario.core.constants.HOUSE_STATE_FILE
import com.adviento.calendario.core.constants.TESTER_GAME_PROGRESS_FILE
import com.adviento.calendario.core.constants.TESTER_HOUSE_STATE_FILE
import com.adviento.calendario.data.game16.DataStoreGameProgressRepository
import com.adviento.calendario.data.game16.SwitchingGameProgressRepository
import com.adviento.calendario.data.house.DataStoreHouseRepository
import com.adviento.calendario.data.house.SwitchingHouseRepository
import com.adviento.calendario.data.progress.gameProgressDataStore
import com.adviento.calendario.data.progress.houseDataStore
import com.adviento.calendario.domain.repository.GameProgressRepository
import com.adviento.calendario.domain.repository.HouseRepository
import com.adviento.calendario.domain.repository.TreeRepository
import com.adviento.calendario.domain.tree.TreeUnlockPolicy
import com.adviento.calendario.data.content.JsonContentRepository
import com.adviento.calendario.data.eastereggs.DataStoreEasterEggRepository
import com.adviento.calendario.data.progress.easterEggDataStore
import com.adviento.calendario.domain.eastereggs.ActivateUiiaiUseCase
import com.adviento.calendario.domain.eastereggs.EasterEggSession
import com.adviento.calendario.domain.eastereggs.MarkEasterEggFoundUseCase
import com.adviento.calendario.domain.eastereggs.ResetEasterEggsUseCase
import com.adviento.calendario.data.progress.DataStoreProgressRepository
import com.adviento.calendario.data.progress.DataStoreTesterSettingsRepository
import com.adviento.calendario.data.progress.SwitchingProgressRepository
import com.adviento.calendario.data.progress.appSettingsDataStore
import com.adviento.calendario.data.progress.progressDataStore
import com.adviento.calendario.data.progress.testerSettingsDataStore
import com.adviento.calendario.data.settings.DataStoreAppSettingsRepository
import com.adviento.calendario.domain.repository.AppSettingsRepository
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.EasterEggRepository
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.repository.TesterSettingsRepository
import com.adviento.calendario.domain.time.AppClock
import com.adviento.calendario.domain.time.ClockDoorAccess
import com.adviento.calendario.domain.time.DoorAccess
import com.adviento.calendario.domain.time.SwitchingDoorAccess
import com.adviento.calendario.domain.time.SystemAppClock
import com.adviento.calendario.domain.time.TesterDoorAccess
import com.adviento.calendario.domain.time.UnlockPolicy
import com.adviento.calendario.domain.usecase.OpenDoorUseCase
import com.adviento.calendario.domain.usecase.SaveDrawingNoteUseCase
import com.adviento.calendario.domain.usecase.SetDrawingPhotoUseCase
import com.adviento.calendario.domain.usecase.SolveHintUseCase
import com.adviento.calendario.domain.usecase.DrawVouchersUseCase
import com.adviento.calendario.domain.usecase.RedeemVoucherUseCase
import com.adviento.calendario.domain.usecase.ValidateCodeUseCase
import com.adviento.calendario.notifications.DoorNotifier
import com.adviento.calendario.notifications.ReminderController
import com.adviento.calendario.notifications.UnlockAlarmScheduler
import com.adviento.calendario.sound.AssetClipPlayer
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.EggClip
import com.adviento.calendario.data.video.GitHubVideoRepository
import com.adviento.calendario.domain.repository.DayVideoRepository
import com.adviento.calendario.sound.AppSound
import com.adviento.calendario.sound.GameSoundPlayer
import com.adviento.calendario.sound.GeneratedSoundEffects
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.sound.SoundEffects
import android.util.Log
import java.io.IOException
import kotlin.random.Random
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val clock: AppClock = SystemAppClock()
    private val unlockPolicy = UnlockPolicy(CALENDAR_YEAR)
    private val realDoorAccess: DoorAccess = ClockDoorAccess(clock, unlockPolicy)
    private val realProgress: ProgressRepository by lazy {
        DataStoreProgressRepository(progressDataStore(dataFile("progress.json"), ioScope))
    }
    private val realTree: TreeRepository by lazy {
        DataStoreTreeRepository(treeDataStore(dataFile(TREE_STATE_FILE), ioScope))
    }
    val treeUnlockPolicy = TreeUnlockPolicy(FORCE_UNLOCK_TREE_TAB)

    private val realHouse: HouseRepository by lazy {
        DataStoreHouseRepository(houseDataStore(dataFile(HOUSE_STATE_FILE), ioScope))
    }
    private val realGame: GameProgressRepository by lazy {
        DataStoreGameProgressRepository(gameProgressDataStore(dataFile(GAME_PROGRESS_FILE), ioScope))
    }

    /** La casa del juego del 16: la real, o la del Tester si se usan las pruebas en la app. */
    val houseRepository: HouseRepository by lazy {
        if (BuildConfig.DEBUG) SwitchingHouseRepository(realHouse, tester.houseRepository, usingTesterData) else realHouse
    }

    /** Niveles, monedas y muebles ganados del juego del 16 (real o del Tester, como la casa). */
    val gameProgress: GameProgressRepository by lazy {
        if (BuildConfig.DEBUG) SwitchingGameProgressRepository(realGame, tester.gameRepository, usingTesterData) else realGame
    }

    /** La pestaña del arbolito aparece cuando se habilita la puerta del 8 (o la del Tester, si se usa). */
    val treeTabVisible: Flow<Boolean> by lazy {
        calendar.doorAccess.unlockedDays.map(treeUnlockPolicy::isTabVisible).distinctUntilChanged()
    }

    /** El atajo al juego aparece cuando se habilita la puerta del 16 (o la del Tester, si se usa). */
    val gameTabVisible: Flow<Boolean> by lazy {
        calendar.doorAccess.unlockedDays.map { GameRules.isGameVisible(it, FORCE_UNLOCK_GAME) }.distinctUntilChanged()
    }

    val contentRepository: ContentRepository = JsonContentRepository(
        readText = { appContext.assets.open(CALENDAR_ASSET).bufferedReader().use { it.readText() } },
        ioDispatcher = Dispatchers.IO,
    )

    val appSettingsRepository: AppSettingsRepository by lazy {
        DataStoreAppSettingsRepository(appSettingsDataStore(dataFile("app_settings.json"), ioScope))
    }

    val soundEffects: SoundEffects = GeneratedSoundEffects(ioScope, Dispatchers.Default)

    /** Videos de cada día, bajados del repo privado (configurado en local.properties) y guardados. */
    val dayVideos: DayVideoRepository by lazy {
        GitHubVideoRepository(
            folder = File(appContext.filesDir, "videos"),
            repo = BuildConfig.VIDEOS_REPO,
            token = BuildConfig.VIDEOS_TOKEN,
            io = Dispatchers.IO,
        )
    }

    /** Efectos que respetan el silencio de la app. */
    val appSound = AppSound { if (appSettingsRepository.settings.first().soundEnabled) soundEffects.play(it) }

    /** Efectos y música del juego del 16 (`assets/audios/juego16/`); respetan el silencio. */
    val gameSounds: GameSoundPlayer by lazy {
        GameSoundPlayer(
            context = appContext,
            scope = ioScope,
            io = Dispatchers.IO,
            soundEnabled = appSettingsRepository.settings.map { it.soundEnabled },
            synth = soundEffects,
        )
    }

    /** Audios de los easter eggs; respetan el silencio y sin archivo usan una duración por defecto. */
    val clipPlayer: ClipPlayer = AssetClipPlayer(
        context = appContext,
        isSoundEnabled = { appSettingsRepository.settings.first().soundEnabled },
        onMissing = { if (it == EggClip.Uiiai) soundEffects.play(SoundEffect.UiiaiMusic) },
        ioDispatcher = Dispatchers.IO,
    )

    val easterEggRepository: EasterEggRepository by lazy {
        DataStoreEasterEggRepository(easterEggDataStore(dataFile("eggs.json"), ioScope))
    }
    val easterEggSession by lazy { EasterEggSession(ioScope, easterEggRepository, Random.Default) }
    val markEasterEggFound by lazy { MarkEasterEggFoundUseCase(easterEggRepository) }
    val resetEasterEggs by lazy { ResetEasterEggsUseCase(easterEggRepository) }
    val activateUiiai by lazy { ActivateUiiaiUseCase(easterEggRepository) }

    val doorNotifier = DoorNotifier(appContext)

    /** Avisos a las 00:00 con el reloj real; el Tester no los cambia. */
    val unlockAlarms = UnlockAlarmScheduler(appContext, clock)

    val reminders: ReminderController by lazy {
        ReminderController(clock, unlockPolicy, appSettingsRepository, unlockAlarms, doorNotifier)
    }

    fun startReminders() {
        reminders.watchSettings(ioScope)
    }

    /** Trabajo corto de los receptores de alarmas: corre fuera del hilo principal y avisa al terminar. */
    fun runReminderWork(onDone: () -> Unit, block: suspend ReminderController.() -> Unit) {
        ioScope.launch {
            try {
                reminders.block()
            } catch (e: IOException) {
                Log.w(TAG, "No se pudieron leer los ajustes de avisos", e)
            } finally {
                onDone()
            }
        }
    }

    /** Solo la versión debug puede mostrar en la app los datos del Tester. */
    val usingTesterData: Flow<Boolean> by lazy {
        if (BuildConfig.DEBUG) {
            tester.settingsRepository.settings.map { it.useInApp }.distinctUntilChanged()
        } else {
            flowOf(false)
        }
    }

    /** Lo que usan el calendario y el detalle del día. */
    val calendar: CalendarSession by lazy {
        if (BuildConfig.DEBUG) {
            CalendarSession(
                SwitchingProgressRepository(realProgress, tester.session.progressRepository, usingTesterData),
                SwitchingDoorAccess(realDoorAccess, tester.session.doorAccess, usingTesterData),
                SwitchingTreeRepository(realTree, tester.session.treeRepository, usingTesterData),
                clock,
            )
        } else {
            CalendarSession(realProgress, realDoorAccess, realTree, clock)
        }
    }

    /** Solo lo usa la versión debug; nunca comparte el progreso real. */
    val tester: TesterContainer by lazy {
        val settings = DataStoreTesterSettingsRepository(
            testerSettingsDataStore(dataFile("tester_settings.json"), ioScope),
        )
        val progress = DataStoreProgressRepository(progressDataStore(dataFile("tester_progress.json"), ioScope))
        val tree = DataStoreTreeRepository(treeDataStore(dataFile(TESTER_TREE_STATE_FILE), ioScope))
        val doors = TesterDoorAccess(settings, realDoorAccess, unlockPolicy)
        TesterContainer(
            settingsRepository = settings,
            session = CalendarSession(progress, doors, tree, clock),
            houseRepository = DataStoreHouseRepository(houseDataStore(dataFile(TESTER_HOUSE_STATE_FILE), ioScope)),
            gameRepository = DataStoreGameProgressRepository(gameProgressDataStore(dataFile(TESTER_GAME_PROGRESS_FILE), ioScope)),
        )
    }

    private companion object {
        const val TAG = "AppContainer"
    }

    private fun dataFile(name: String) = File(appContext.filesDir, "datastore/$name")
}

class CalendarSession(
    val progressRepository: ProgressRepository,
    val doorAccess: DoorAccess,
    val treeRepository: TreeRepository,
    clock: AppClock,
) {
    val openDoor = OpenDoorUseCase(progressRepository, doorAccess, clock)
    val validateCode = ValidateCodeUseCase(progressRepository, clock)
    val drawVouchers = DrawVouchersUseCase(progressRepository)
    val solveHint = SolveHintUseCase(progressRepository, clock)
    val redeemVoucher = RedeemVoucherUseCase(progressRepository)
    val saveDrawingNote = SaveDrawingNoteUseCase(progressRepository)
    val setDrawingPhoto = SetDrawingPhotoUseCase(progressRepository)
}

class TesterContainer(
    val settingsRepository: TesterSettingsRepository,
    val session: CalendarSession,
    val houseRepository: HouseRepository,
    val gameRepository: GameProgressRepository,
)
