// domain/model/StreakStats.kt
package dev.samandar.statistics.domain.model

import java.time.LocalDate

data class StreakStats(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastCompletedDate: LocalDate? = null,
    val isStreakActive: Boolean = false,
) {
    val isNewRecord: Boolean get() = currentStreak > 0 && currentStreak >= longestStreak

    /** Streak bor, lekin bugun hali "olov yonmagan" — uzilish xavfi */
    val isAtRisk: Boolean get() = currentStreak > 0 && !isStreakActive
}