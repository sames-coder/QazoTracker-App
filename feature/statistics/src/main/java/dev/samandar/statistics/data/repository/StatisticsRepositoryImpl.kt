package dev.samandar.statistics.data.repository

import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.dao.QazoCalendarDao
import dev.samandar.core.database.dao.QazoDao
import dev.samandar.core.database.dao.QazoLogAndStreakDao
import dev.samandar.core.database.entity.QazoCalendarEntity
import dev.samandar.core.model.NamozType
import dev.samandar.statistics.domain.model.DailyProgress
import dev.samandar.statistics.domain.model.DayStatus
import dev.samandar.statistics.domain.model.MonthlyDayProgress
import dev.samandar.statistics.domain.model.MonthlyQazoStats
import dev.samandar.statistics.domain.model.WeeklyStats
import dev.samandar.statistics.domain.repository.StatisticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton
import dev.samandar.statistics.domain.model.NamozTypeStat
import dev.samandar.statistics.domain.model.StreakStats
import kotlinx.coroutines.flow.combine

private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
private val NAMOZ_NAMES = listOf("Bomdod", "Peshin", "Asr", "Shom", "Xufton", "Vitr")
private const val MAX_DAILY_NAMOZ_COUNT = 6

@Singleton
class StatisticsRepositoryImpl @Inject constructor(
    private val qazoCalendarDao: QazoCalendarDao,
    private val userPreferences: UserPreferences, // ✅ YANGI
    private val qazoDao: QazoDao,
    private val qazoLogAndStreakDao: QazoLogAndStreakDao,
    ) : StatisticsRepository {

    override fun observeWeeklyStats(
        referenceDate: LocalDate,
        weekOffset: Int,
    ): Flow<WeeklyStats> {
        val baseMonday = referenceDate.with(DayOfWeek.MONDAY)
        val weekStart = baseMonday.plusWeeks(weekOffset.toLong())
        val weekEnd = weekStart.plusDays(6)

        return qazoCalendarDao.getCalendarDaysBetweenFlow(
            startDate = weekStart.format(DATE_FMT),
            endDate = weekEnd.format(DATE_FMT),
        ).map { calendarDays ->
            calendarDays.toWeeklyStats(weekStart = weekStart, weekEnd = weekEnd, today = referenceDate)
        }
    }

    // ✅ YANGI: oylik statistika
    override fun observeMonthlyStats(
        referenceDate: LocalDate,
        monthOffset: Int,
    ): Flow<MonthlyQazoStats> {
        val baseMonth = YearMonth.from(referenceDate).plusMonths(monthOffset.toLong())
        val monthStart = baseMonth.atDay(1)
        val monthEnd = baseMonth.atEndOfMonth()

        return qazoCalendarDao.getCalendarDaysBetweenFlow(
            startDate = monthStart.format(DATE_FMT),
            endDate = monthEnd.format(DATE_FMT),
        ).map { calendarDays ->
            calendarDays.toMonthlyStats(monthStart = monthStart, monthEnd = monthEnd, today = referenceDate)
        }
    }

    // ─── Weekly mapper ─────────────────────────────────────────────────────

    private fun List<QazoCalendarEntity>.toWeeklyStats(
        weekStart: LocalDate,
        weekEnd: LocalDate,
        today: LocalDate,
    ): WeeklyStats {
        val byDate = associateBy { it.qazoDate }

        val dailyProgress = generateSequence(weekStart) { it.plusDays(1) }
            .takeWhile { !it.isAfter(weekEnd) }
            .map { date ->
                val entity = byDate[date.format(DATE_FMT)]
                val readCount = entity?.readCount ?: 0
                val progress = (readCount / MAX_DAILY_NAMOZ_COUNT.toFloat()).coerceIn(0f, 1f)
                val isFuture = date.isAfter(today)
                val status = statusFor(readCount, isFuture)
                val (readNames, missedNames) = resolveNamozNames(entity, readCount, isFuture)

                DailyProgress(
                    date = date,
                    dayLabel = date.dayOfWeek.toUzbekShortLabel(),
                    progress = progress,
                    status = status,
                    readNamozNames = readNames,
                    missedNamozNames = missedNames,
                    readCount = readCount,
                    totalCount = MAX_DAILY_NAMOZ_COUNT,
                )
            }
            .toList()

        val evaluable = dailyProgress.filter { it.status != DayStatus.NONE }
        val completedDays = evaluable.count { it.status == DayStatus.FULL }
        val missedDays = evaluable.count { it.status == DayStatus.MISSED }
        val avgProgress = if (evaluable.isEmpty()) 0f else evaluable.map { it.progress }.average().toFloat()

        return WeeklyStats(
            weekStart = weekStart,
            weekEnd = weekEnd,
            dailyProgress = dailyProgress,
            completedDays = completedDays,
            missedDays = missedDays,
            weeklyPercentage = (avgProgress * 100).toInt(),
            weeklyAverage = avgProgress,
        )
    }

    // ─── Monthly mapper ────────────────────────────────────────────────────

    private fun List<QazoCalendarEntity>.toMonthlyStats(
        monthStart: LocalDate,
        monthEnd: LocalDate,
        today: LocalDate,
    ): MonthlyQazoStats {
        val byDate = associateBy { it.qazoDate }

        val dailyProgress = generateSequence(monthStart) { it.plusDays(1) }
            .takeWhile { !it.isAfter(monthEnd) }
            .map { date ->
                val entity = byDate[date.format(DATE_FMT)]
                val readCount = entity?.readCount ?: 0
                val isFuture = date.isAfter(today)
                val status = statusFor(readCount, isFuture)
                val (readNames, missedNames) = resolveNamozNames(entity, readCount, isFuture)

                MonthlyDayProgress(
                    date = date,
                    status = status,
                    readCount = readCount,
                    totalCount = MAX_DAILY_NAMOZ_COUNT,
                    readNamozNames = readNames,
                    missedNamozNames = missedNames,
                )
            }
            .toList()

        return MonthlyQazoStats(
            monthStart = monthStart,
            dailyProgress = dailyProgress,
        )
    }

    // ─── Shared helpers ────────────────────────────────────────────────────

    private fun statusFor(readCount: Int, isFuture: Boolean): DayStatus = when {
        isFuture -> DayStatus.NONE
        readCount <= 0 -> DayStatus.MISSED
        readCount >= MAX_DAILY_NAMOZ_COUNT -> DayStatus.FULL
        else -> DayStatus.PARTIAL
    }

    private fun resolveNamozNames(
        entity: QazoCalendarEntity?,
        readCount: Int,
        isFuture: Boolean,
    ): Pair<List<String>, List<String>> {
        if (isFuture || entity == null) return emptyList<String>() to emptyList()
        val read = NAMOZ_NAMES.take(readCount.coerceIn(0, MAX_DAILY_NAMOZ_COUNT))
        val missed = NAMOZ_NAMES.drop(readCount.coerceIn(0, MAX_DAILY_NAMOZ_COUNT))
        return read to missed
    }


    override fun observeTrackingStartDate(): Flow<LocalDate> =
        userPreferences.baloghatDate



    override fun observeFocusMonthOffset(referenceDate: LocalDate): Flow<Int> =
        qazoCalendarDao.observeEarliestIncompleteDateFlow().map { dateStr ->
            val focusDate = dateStr
                ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                ?: referenceDate // hech narsa qolmagan bo'lsa — joriy oyga tushamiz
            val focusMonth = YearMonth.from(focusDate)
            val currentMonth = YearMonth.from(referenceDate)
            -ChronoUnit.MONTHS.between(focusMonth, currentMonth).toInt()
        }



    private val NAMOZ_ORDER = listOf(
        NamozType.BOMDOD, NamozType.PESHIN, NamozType.ASR,
        NamozType.SHOM, NamozType.XUFTON, NamozType.VITR,
    )

    override fun observeNamozTypeStats(): Flow<List<NamozTypeStat>> =
        qazoDao.getAllQazoFlow().map { list ->
            list.map { entity ->
                NamozTypeStat(
                    type = entity.namozType,
                    totalDays = entity.totalDays,
                    readDays = entity.readDays,
                )
            }.sortedBy { NAMOZ_ORDER.indexOf(it.type) } // ✅ Bomdod → Vitr qat'iy tartib
        }


    override fun observeStreakStats(): Flow<StreakStats> =
        qazoLogAndStreakDao.observeStreakFlow().map { entity ->
            if (entity == null) return@map StreakStats()
            StreakStats(
                currentStreak = entity.currentStreak,
                longestStreak = entity.longest_streak,
                lastCompletedDate = entity.lastCompletedDate
                    .takeIf { it.isNotBlank() }
                    ?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
                isStreakActive = entity.isStreakActive,
            )
        }



    override fun observeEstimatedFinishDate(referenceDate: LocalDate): Flow<String> =
        combine(
            qazoDao.observeTotalRemaining(),
            userPreferences.dailyTarget,
        ) { remaining, target ->
            val totalRemaining = remaining ?: 0
            val safeTarget = target.coerceAtLeast(1)

            if (totalRemaining <= 0) return@combine referenceDate.year.toString()

            val daysToFinish = (totalRemaining.toDouble() / safeTarget)
                .coerceAtLeast(1.0)
                .toLong()

            referenceDate.plusDays(daysToFinish).year.toString()
        }
}

private fun DayOfWeek.toUzbekShortLabel(): String = when (this) {
    DayOfWeek.MONDAY -> "Du"
    DayOfWeek.TUESDAY -> "Se"
    DayOfWeek.WEDNESDAY -> "Ch"
    DayOfWeek.THURSDAY -> "Pa"
    DayOfWeek.FRIDAY -> "Ju"
    DayOfWeek.SATURDAY -> "Sh"
    DayOfWeek.SUNDAY -> "Ya"
}