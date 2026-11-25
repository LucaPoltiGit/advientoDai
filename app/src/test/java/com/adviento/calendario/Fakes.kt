package com.adviento.calendario

import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.domain.repository.TesterSettingsRepository
import com.adviento.calendario.domain.time.DoorAccess
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.TesterSettings
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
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

class FakeDoorAccess(vararg days: Int) : DoorAccess {
    override val unlockedDays = MutableStateFlow(days.toSet())
}

class FakeContentRepository(var result: ContentResult = ContentResult.Ready(testCalendar())) : ContentRepository {
    override suspend fun load(): ContentResult = result
}
