package com.adviento.calendario.model

data class AdventProgress(private val days: Map<Int, DayProgress> = emptyMap()) {
    fun day(number: Int): DayProgress = days[number] ?: DayProgress()

    fun with(number: Int, progress: DayProgress): AdventProgress = copy(days = days + (number to progress))

    fun entries(): Map<Int, DayProgress> = days
}
