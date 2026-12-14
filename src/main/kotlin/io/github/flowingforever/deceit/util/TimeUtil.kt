package io.github.flowingforever.deceit.util

object TimeUtil {

    fun ticksIntoReadableFormat(ticks: Long): String {
        val seconds = (ticks / 20L).coerceAtLeast(0L)
        return String.format("%d:%02d", seconds / 60L, seconds % 60L)
    }
}
