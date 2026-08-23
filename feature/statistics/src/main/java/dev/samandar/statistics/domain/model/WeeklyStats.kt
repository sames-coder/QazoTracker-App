package dev.samandar.statistics.domain.model

import java.time.LocalDate

enum class DayStatus { FULL, PARTIAL, MISSED, NONE }

/**
 * Bir kunlik namoz statistikasi.
 * [readNamozNames]  — o'qilgan namozlar ro'yxati (tooltip uchun)
 * [missedNamozNames] — o'qilmagan namozlar ro'yxati (tooltip uchun)
 */
data class DailyProgress(
    val date: LocalDate,
    val dayLabel: String,          // "Du", "Se", ...
    val progress: Float,           // 0f..1f
    val status: DayStatus,
    val readNamozNames: List<String> = emptyList(),
    val missedNamozNames: List<String> = emptyList(),
    val readCount: Int = 0,
    val totalCount: Int = 6,
)

data class WeeklyStats(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val dailyProgress: List<DailyProgress>,
    val completedDays: Int,
    val missedDays: Int,
    val weeklyPercentage: Int,       // 0..100
    val weeklyAverage: Float,        // 0f..1f
)