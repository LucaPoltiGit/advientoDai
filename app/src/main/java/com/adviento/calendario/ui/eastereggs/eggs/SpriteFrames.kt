package com.adviento.calendario.ui.eastereggs.eggs

import kotlinx.coroutines.delay

/** Pasa los [frames] de a uno, [millis] cada uno. */
internal suspend fun playFrames(frames: Iterable<Int>, millis: Long, show: (Int) -> Unit) {
    for (frame in frames) {
        show(frame)
        delay(millis)
    }
}
