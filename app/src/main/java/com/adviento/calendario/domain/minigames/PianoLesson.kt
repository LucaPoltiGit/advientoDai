package com.adviento.calendario.domain.minigames

/**
 * Tutorial del piano: una canción nota a nota. [next] es el semitono (0 = do) de la tecla que
 * toca apretar; una tecla equivocada suena pero no avanza. Terminada, [next] queda en `null`.
 */
data class PianoLesson(val notes: List<Int>, val position: Int = 0) {

    val next: Int? get() = notes.getOrNull(position)

    val isFinished: Boolean get() = position >= notes.size

    /** Devuelve la lección después de apretar [semitone]. */
    fun press(semitone: Int): PianoLesson = if (semitone == next) copy(position = position + 1) else this

    fun restart(): PianoLesson = copy(position = 0)

    companion object {
        private const val DO = 0
        private const val RE = 2
        private const val MI = 4
        private const val FA = 5
        private const val SOL = 7
        private const val LA = 9
        private const val SI_BEMOL = 10

        /** "We Wish You a Merry Christmas", en fa, dentro de la octava del piano. */
        val MerryChristmas = PianoLesson(
            listOf(
                DO, FA, FA, SOL, FA, MI, RE, RE,
                RE, SOL, SOL, LA, SOL, FA, MI, DO,
                DO, LA, LA, SI_BEMOL, LA, SOL, FA, RE,
                DO, RE, SOL, MI, FA,
            ),
        )
    }
}
