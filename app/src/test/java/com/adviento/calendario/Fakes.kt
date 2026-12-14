package com.adviento.calendario

import com.adviento.calendario.model.game16.GameProgress
import com.adviento.calendario.model.house.HouseState
import com.adviento.calendario.domain.repository.GameProgressRepository
import com.adviento.calendario.domain.repository.HouseRepository
import com.adviento.calendario.domain.repository.AppSettingsRepository
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.DayVideoRepository
import com.adviento.calendario.domain.repository.VideoState
import com.adviento.calendario.domain.repository.EasterEggRepository
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.repository.TesterSettingsRepository
import com.adviento.calendario.domain.repository.TreeRepository
import com.adviento.calendario.model.TreeState
import com.adviento.calendario.domain.time.DoorAccess
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.AppSettings
import com.adviento.calendario.model.EasterEggState
import com.adviento.calendario.model.TesterSettings
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.sound.SoundEffects
import java.io.IOException
import java.time.Duration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update

class FakeProgressRepository : ProgressRepository {
    override val progress = MutableStateFlow(AdventProgress())
    var failWrites = false

    override suspend fun update(transform: (AdventProgress) -> AdventProgress) {
        if (failWrites) throw IOException("sin espacio")
        progress.update(transform)
    }

    override suspend fun reset() = update { AdventProgress() }
}

class FakeTesterSettingsRepository : TesterSettingsRepository {
    override val settings = MutableStateFlow(TesterSettings())

    override suspend fun update(transform: (TesterSettings) -> TesterSettings) = settings.update(transform)
}

class FakeAppSettingsRepository : AppSettingsRepository {
    override val settings = MutableStateFlow(AppSettings())

    override suspend fun update(transform: (AppSettings) -> AppSettings) = settings.update(transform)
}

class FakeDoorAccess(vararg days: Int) : DoorAccess {
    override val unlockedDays = MutableStateFlow(days.toSet())
    var waits: Map<Int, Duration> = emptyMap()

    override suspend fun timeUntilUnlock(day: Int): Duration? =
        if (day in unlockedDays.value) null else waits[day] ?: Duration.ofDays(1)
}

class FakeContentRepository(var result: ContentResult = ContentResult.Ready(testCalendar())) : ContentRepository {
    override suspend fun load(): ContentResult = result
}

class FakeSoundEffects : SoundEffects {
    val played = mutableListOf<SoundEffect>()

    override fun play(effect: SoundEffect) {
        played += effect
    }
}

class FakeEasterEggRepository : EasterEggRepository {
    override val state = MutableStateFlow(EasterEggState())

    override suspend fun update(transform: (EasterEggState) -> EasterEggState) = state.update(transform)
}

/** Videos de prueba: cada día devuelve lo que diga [states] (por defecto, que todavía no está). */
class FakeDayVideoRepository(var states: Map<Int, List<VideoState>> = emptyMap()) : DayVideoRepository {
    var cleared = 0
    val refreshed = mutableListOf<Int>()

    override fun load(day: Int, refresh: Boolean): Flow<VideoState> {
        if (refresh) refreshed += day
        return flowOf(*(states[day] ?: listOf(VideoState.NotYet)).toTypedArray())
    }

    override suspend fun clearDownloads() {
        cleared++
    }
}


class FakeTreeRepository : TreeRepository {
    override val state = MutableStateFlow(TreeState())
    var failWrites = false

    override suspend fun update(transform: (TreeState) -> TreeState) {
        if (failWrites) throw IOException("sin espacio")
        state.update(transform)
    }
}

class FakeHouseRepository : HouseRepository {
    override val state = MutableStateFlow(HouseState())

    override suspend fun update(transform: (HouseState) -> HouseState) {
        state.update(transform)
    }
}

class FakeGameProgressRepository : GameProgressRepository {
    override val progress = MutableStateFlow(GameProgress())

    override suspend fun update(transform: (GameProgress) -> GameProgress) {
        progress.update(transform)
    }
}
