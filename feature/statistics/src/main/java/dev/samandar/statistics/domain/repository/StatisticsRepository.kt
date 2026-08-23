package dev.samandar.statistics.domain.repository

import dev.samandar.statistics.domain.model.MonthlyQazoStats
import dev.samandar.statistics.domain.model.NamozTypeStat
import dev.samandar.statistics.domain.model.StreakStats
import dev.samandar.statistics.domain.model.WeeklyStats
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface StatisticsRepository {
    fun observeWeeklyStats(
        referenceDate: LocalDate = LocalDate.now(),
        weekOffset: Int = 0,
    ): Flow<WeeklyStats>

    fun observeMonthlyStats(
        referenceDate: LocalDate = LocalDate.now(),
        monthOffset: Int = 0,
    ): Flow<MonthlyQazoStats>

    fun observeTrackingStartDate(): Flow<LocalDate>

    /**
     * ✅ YANGI: "hozir aktiv ishlanayotgan oy" — eng qadimgi hali to'liq
     * yopilmagan qazo kuni qaysi oyga tegishli bo'lsa, o'sha oyning
     * joriy oyga nisbatan offseti (0 yoki manfiy son). Agar hamma narsa
     * yopilgan bo'lsa (qazo qolmagan) — joriy oy (0) qaytariladi.
     */
    fun observeFocusMonthOffset(referenceDate: LocalDate = LocalDate.now()): Flow<Int>

    fun observeNamozTypeStats(): Flow<List<NamozTypeStat>>

    fun observeStreakStats(): Flow<StreakStats>

    fun observeEstimatedFinishDate(referenceDate: LocalDate = LocalDate.now()): Flow<String>

}