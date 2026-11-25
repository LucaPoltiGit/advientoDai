package com.adviento.calendario

import android.content.Context
import com.adviento.calendario.core.constants.CALENDAR_ASSET
import com.adviento.calendario.core.constants.CALENDAR_YEAR
import com.adviento.calendario.data.content.JsonContentRepository
import com.adviento.calendario.data.progress.DataStoreProgressRepository
import com.adviento.calendario.data.progress.DataStoreTesterSettingsRepository
import com.adviento.calendario.data.progress.progressDataStore
import com.adviento.calendario.data.progress.testerSettingsDataStore
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.repository.TesterSettingsRepository
import com.adviento.calendario.domain.time.AppClock
import com.adviento.calendario.domain.time.ClockDoorAccess
import com.adviento.calendario.domain.time.DoorAccess
import com.adviento.calendario.domain.time.SystemAppClock
import com.adviento.calendario.domain.time.TesterDoorAccess
import com.adviento.calendario.domain.time.UnlockPolicy
import com.adviento.calendario.domain.usecase.OpenDoorUseCase
import com.adviento.calendario.domain.usecase.SetVoucherRedeemedUseCase
import com.adviento.calendario.domain.usecase.ValidateCodeUseCase
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val clock: AppClock = SystemAppClock()
    private val unlockPolicy = UnlockPolicy(CALENDAR_YEAR)

    val contentRepository: ContentRepository = JsonContentRepository(
        readText = { appContext.assets.open(CALENDAR_ASSET).bufferedReader().use { it.readText() } },
        ioDispatcher = Dispatchers.IO,
    )

    val doorAccess: DoorAccess = ClockDoorAccess(clock, unlockPolicy)

    val progressRepository: ProgressRepository by lazy {
        DataStoreProgressRepository(progressDataStore(dataFile("progress.json"), ioScope))
    }

    /** Solo lo usa la versión debug; nunca comparte el progreso real. */
    val tester: TesterContainer by lazy {
        val settings = DataStoreTesterSettingsRepository(
            testerSettingsDataStore(dataFile("tester_settings.json"), ioScope),
        )
        val progress = DataStoreProgressRepository(progressDataStore(dataFile("tester_progress.json"), ioScope))
        TesterContainer(settings, progress, TesterDoorAccess(settings, doorAccess, unlockPolicy), clock)
    }

    private fun dataFile(name: String) = File(appContext.filesDir, "datastore/$name")
}

class TesterContainer(
    val settingsRepository: TesterSettingsRepository,
    val progressRepository: ProgressRepository,
    val doorAccess: DoorAccess,
    clock: AppClock,
) {
    val openDoor = OpenDoorUseCase(progressRepository, doorAccess, clock)
    val validateCode = ValidateCodeUseCase(progressRepository, clock)
    val setVoucherRedeemed = SetVoucherRedeemedUseCase(progressRepository, clock)
}
