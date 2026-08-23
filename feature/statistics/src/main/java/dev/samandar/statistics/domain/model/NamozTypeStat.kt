package dev.samandar.statistics.domain.model

import dev.samandar.core.model.NamozType

data class NamozTypeStat(
    val type: NamozType,
    val totalDays: Int,
    val readDays: Int,
) {
    val remaining: Int get() = (totalDays - readDays).coerceAtLeast(0)

    /** Bajarilgan foiz — progress bar aynan shu asosida chiziladi */
    val percentComplete: Float
        get() = if (totalDays <= 0) 0f else (readDays / totalDays.toFloat()).coerceIn(0f, 1f)
}