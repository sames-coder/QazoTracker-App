package dev.samandar.statistics.domain.model

import java.time.LocalDate

data class MonthlyDayProgress(
    val date: LocalDate,
    val status: DayStatus,
    val readCount: Int = 0,
    val totalCount: Int = 6,
    val readNamozNames: List<String> = emptyList(),
    val missedNamozNames: List<String> = emptyList(),
)

data class MonthlyQazoStats(
    val monthStart: LocalDate,
    val dailyProgress: List<MonthlyDayProgress>,
)