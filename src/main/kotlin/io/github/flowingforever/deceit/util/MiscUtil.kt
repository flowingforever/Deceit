package io.github.flowingforever.deceit.util

import java.util.*

object MiscUtil {

    fun fromStringOrNull(s: String?): UUID? {
        if (s.isNullOrEmpty()) return null
        return try {
            UUID.fromString(s)
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
