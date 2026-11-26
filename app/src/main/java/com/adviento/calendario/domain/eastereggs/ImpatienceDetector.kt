package com.adviento.calendario.domain.eastereggs

/** Detecta varios toques seguidos sobre la misma puerta bloqueada. */
class ImpatienceDetector(private val taps: Int = 3, private val windowMillis: Long = 2_500) {
    private var day: Int? = null
    private val times = ArrayDeque<Long>()

    /** Devuelve `true` en el toque que completa la racha; después vuelve a contar desde cero. */
    fun register(day: Int, nowMillis: Long): Boolean {
        if (this.day != day) {
            this.day = day
            times.clear()
        }
        times.addLast(nowMillis)
        while (times.isNotEmpty() && nowMillis - times.first() > windowMillis) times.removeFirst()
        if (times.size < taps) return false
        times.clear()
        return true
    }
}
