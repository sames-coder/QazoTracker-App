package dev.samandar.core.database.repository

import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.dao.QazoCalendarDao
import dev.samandar.core.database.dao.QazoDao
import dev.samandar.core.database.dao.QazoLogAndStreakDao
import dev.samandar.core.database.entity.QazoCalendarEntity
import dev.samandar.core.database.entity.QazoEntity
import dev.samandar.core.database.entity.StreakEntity
import dev.samandar.core.database.calculation.OnboardingInput
import dev.samandar.core.database.calculation.QazoCalculator
import dev.samandar.core.model.NamozType
import dev.samandar.core.model.UzbekRegion
import dev.samandar.core.model.toAladhanCityName
import dev.samandar.network.api.PrayerApi
import dev.samandar.network.dto.PrayerTimesDto
import dev.samandar.network.dto.toAppDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
private val ALADHAN_DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

@Singleton
class QazoRepository @Inject constructor(
    private val qazoDao: QazoDao,
    private val qazoCalendarDao: QazoCalendarDao,
    private val qazoLogAndStreakDao: QazoLogAndStreakDao,
    private val userPreferences: UserPreferences,
    private val prayerApi: PrayerApi,
    private val qazoCalculator: QazoCalculator,
) {
    private val repositoryScope = CoroutineScope(Dispatchers.IO)
    private val writeMutex = Mutex()

    // ── Kuzatuvchi oqimlar ──────────────────────────────────────────────────
    fun observeAllQazos(): Flow<List<QazoEntity>>               = qazoDao.getAllQazoFlow()
    fun observeTotalRemaining(): Flow<Int?>                     = qazoDao.observeTotalRemaining()
    fun observeTodayCompleted(dateStr: String): Flow<Int>       = qazoDao.observeTodayCompleted(dateStr)
    fun observeCalendarMonth(yearMonth: String): Flow<List<QazoCalendarEntity>> =
        qazoCalendarDao.getCalendarMonthFlow(yearMonth)
    fun observeStreak(): Flow<StreakEntity?>                     = qazoLogAndStreakDao.observeStreakFlow()
    val dailyTarget: Flow<Int>                                  = userPreferences.dailyTarget

    // ── Prayer Times ─────────────────────────────────────────────────────────
    val prayerTimesFlow: Flow<PrayerTimesDto> = userPreferences.selectedRegion
        .flatMapLatest { region -> observePrayerTimes(region, LocalDate.now()) }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = repositoryScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = defaultPrayerTimes(),
        )

    fun observePrayerTimes(region: UzbekRegion, date: LocalDate): Flow<PrayerTimesDto> = flow {
        emit(
            runCatching {
                prayerApi.getTimingsByCity(
                    date = date.format(ALADHAN_DATE_FMT),
                    city = region.toAladhanCityName(),
                ).toAppDto()
            }.getOrElse { defaultPrayerTimes() }
        )
    }.flowOn(Dispatchers.IO)

    suspend fun setReminderEnabled(type: NamozType?, enabled: Boolean) {
        // TODO: WorkManager / AlarmManager orqali eslatmani (qayta)rejalashtirish
    }

    // ── Asosiy amallar ──────────────────────────────────────────────────────

    suspend fun markQazoDone(type: NamozType) = writeMutex.withLock {
        val startDateStr = debtStartDate()
        val targetDay = qazoCalendarDao.findOldestUnreadDay(
            namozColumn = type.name.lowercase(),
            startDate   = startDateStr,
        ) ?: return@withLock

        applyIncrement(type, targetDay)
    }

    suspend fun markQazoDoneForDate(type: NamozType, targetDate: String) = writeMutex.withLock {
        val targetDay = qazoCalendarDao.getCalendarDay(targetDate) ?: return@withLock
        if (targetDay.valueFor(type) == 1) return@withLock
        applyIncrement(type, targetDay)
    }

    suspend fun undoLastQazo(type: NamozType) = writeMutex.withLock {
        val todayStr = today()
        val lastLog = qazoLogAndStreakDao
            .getLogsBetweenDates(todayStr, todayStr)
            .take(1).first()
            .lastOrNull { it.namozType == type && it.amount > 0 } ?: return@withLock

        val targetDay = qazoCalendarDao.getCalendarDay(lastLog.targetQazoDate) ?: return@withLock
        val updatedDay = targetDay.updatedWith(type, increment = false)

        qazoLogAndStreakDao.executeQazoUndo(
            logId           = lastLog.id,
            type            = type,
            targetQazoDate  = lastLog.targetQazoDate,
            calendarDay     = updatedDay,
            qazoDao         = qazoDao,
            calendarDao     = qazoCalendarDao,
        )
        recalculateStreak()
    }

    /**
     * Fallback seeding: [qazoDao] bo'sh bo'lsa (masalan, DB tozalanib ketgan, lekin
     * onboarding preferences saqlanib qolgan holatda), onboardingda ishlatilgan bilan
     * BIR XIL [QazoCalculator] orqali qayta hisoblaydi — shu bilan uzilish, uzrli
     * kunlar va oldindan o'qilgan qazolar bu yerda ham hurmat qilinadi.
     */
    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (!userPreferences.isOnboardingCompleted.first()) return@withContext

        val name = userPreferences.userName.first()
        val isMale = userPreferences.userIsMale.first()
        val birthDate = userPreferences.birthDate.first()
        val baloghatDate = userPreferences.baloghatDate.first()
        val startPrayingDate = userPreferences.startPrayingDate.first()
        val dailyTargetValue = userPreferences.dailyTarget.take(1).first()

        if (qazoDao.getAllQazoFlow().take(1).first().isEmpty()) {
            val input = OnboardingInput(
                name = name,
                isMale = isMale,
                birthDate = birthDate,
                baloghatDate = baloghatDate,
                startPrayingDate = startPrayingDate,
                interruptionDays = userPreferences.interruptionDays.first(),
                preAppQazoDays = userPreferences.preAppQazoDays.first(),
                excusedPrayerDays = userPreferences.excusedPrayerDays.first(),
                dailyTarget = dailyTargetValue,
            )
            val qazoProgressList = qazoCalculator.calculate(input)

            qazoDao.insertQazoList(
                qazoProgressList.map { progress ->
                    QazoEntity(
                        namozType = progress.namozType,
                        totalDays = progress.totalNeeded,
                        readDays = 0,
                        dailyTarget = dailyTargetValue,
                    )
                }
            )
        }

        val oldestDay = qazoCalendarDao.findAbsoluteOldestDay()
        if (oldestDay == null || LocalDate.parse(oldestDay).isAfter(baloghatDate)) {
            seedCalendarTable(baloghatStart = baloghatDate, trackingStart = startPrayingDate)
        }
        syncCalendarStatusesIfDatesChanged(baloghatDate, startPrayingDate)
    }

    private suspend fun syncCalendarStatusesIfDatesChanged(
        baloghatDate: LocalDate,
        startPrayingDate: LocalDate,
    ) {
        val (lastBaloghat, lastStartPraying) = userPreferences.lastSyncedDates.first()

        val datesChanged = lastBaloghat != baloghatDate.toString() ||
                lastStartPraying != startPrayingDate.toString()

        if (datesChanged) {
            resyncCalendarStatuses()
            userPreferences.saveLastSyncedDates(baloghatDate, startPrayingDate)
        }
    }

    suspend fun checkAndProcessMidnightSync() {
        val todayStr = today()
        if (userPreferences.lastSyncDate.first() != todayStr) {
            qazoDao.runDailyMidnightSync()
            qazoCalendarDao.insertCalendarDays(listOf(QazoCalendarEntity(qazoDate = todayStr)))
            userPreferences.setLastSyncDate(todayStr)
        }
    }

    suspend fun markTodayPrayerDone(type: NamozType)   = qazoDao.updateTodayChecklistStatus(type, true)
    suspend fun unmarkTodayPrayerDone(type: NamozType) = qazoDao.updateTodayChecklistStatus(type, false)

    suspend fun canMarkPrayer(type: NamozType, targetDate: String): Boolean {
        val startDate = debtStartDate()
        val gapExists = qazoCalendarDao.hasGapBefore(
            namozColumn = type.name.lowercase(),
            beforeDate  = targetDate,
            startDate   = startDate,
        )
        return !gapExists
    }

    private suspend fun applyIncrement(type: NamozType, targetDay: QazoCalendarEntity) {
        val updatedDay = targetDay.updatedWith(type, increment = true)
        qazoCalendarDao.updateCalendarDay(updatedDay)

        qazoLogAndStreakDao.executeQazoIncrement(
            type            = type,
            todayDate       = today(),
            targetQazoDate  = targetDay.qazoDate,
            calendarDay     = updatedDay,
            qazoDao         = qazoDao,
            calendarDao     = qazoCalendarDao,
        )
        recalculateStreak()
    }

    private fun QazoCalendarEntity.valueFor(type: NamozType): Int = when (type) {
        NamozType.BOMDOD -> bomdod
        NamozType.PESHIN -> peshin
        NamozType.ASR    -> asr
        NamozType.SHOM   -> shom
        NamozType.XUFTON -> xufton
        NamozType.VITR   -> vitr
    }
    private suspend fun debtStartDate(): String =
        userPreferences.baloghatDate.first().format(DATE_FMT)

    private fun today(): String = LocalDate.now().format(DATE_FMT)

    private fun defaultPrayerTimes() =
        PrayerTimesDto("03:30", "05:00", "12:40", "17:25", "19:50", "21:20")

    private suspend fun seedCalendarTable(baloghatStart: LocalDate, trackingStart: LocalDate) {
        val today = LocalDate.now()

        val days = generateSequence(baloghatStart) { it.plusDays(1) }
            .takeWhile { !it.isAfter(today) }
            .map { date ->
                when {
                    date.isBefore(trackingStart) ->
                        QazoCalendarEntity(qazoDate = date.format(DATE_FMT))

                    date.isBefore(today) ->
                        QazoCalendarEntity(
                            qazoDate = date.format(DATE_FMT),
                            bomdod = 1, peshin = 1, asr = 1,
                            shom = 1, xufton = 1, vitr = 1,
                        ).recalculateReadCount()

                    else ->
                        QazoCalendarEntity(qazoDate = date.format(DATE_FMT))
                }
            }
            .toList()
        qazoCalendarDao.insertCalendarDaysForce(days)
    }

    private suspend fun recalculateStreak() {
        val todayStr      = today()
        val yesterdayStr  = LocalDate.now().minusDays(1).format(DATE_FMT)
        val todayLogs     = qazoLogAndStreakDao.getLogsBetweenDates(todayStr, todayStr).take(1).first()
        val currentTarget = userPreferences.dailyTarget.take(1).first()
        val isTodayDone   = todayLogs.count { it.amount > 0 } >= currentTarget

        val existing  = qazoLogAndStreakDao.getStreak() ?: StreakEntity()
        val lastDate  = existing.lastCompletedDate

        val newStreak = when {
            !isTodayDone               -> existing.currentStreak
            lastDate.isEmpty()         -> 1
            lastDate == todayStr       -> existing.currentStreak
            lastDate == yesterdayStr   -> existing.currentStreak + 1
            else                       -> 1
        }

        qazoLogAndStreakDao.updateStreak(
            existing.copy(
                currentStreak     = newStreak,
                longest_streak    = maxOf(newStreak, existing.longest_streak),
                lastCompletedDate = if (isTodayDone) todayStr else lastDate,
                isStreakActive    = isTodayDone || lastDate == yesterdayStr,
            )
        )
    }

    suspend fun findEarliestUnreadDate(type: NamozType): LocalDate? {
        val startDate = debtStartDate()
        val oldest = qazoCalendarDao.findOldestUnreadDay(
            namozColumn = type.name.lowercase(),
            startDate   = startDate,
        )
        return oldest?.qazoDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    }

    suspend fun resyncCalendarStatuses() = writeMutex.withLock {
        val baloghatDate      = userPreferences.baloghatDate.first()
        val startPrayingDate  = userPreferences.startPrayingDate.first()
        val today             = LocalDate.now()

        if (baloghatDate.isAfter(startPrayingDate)) return@withLock

        val qazoDays = generateSequence(baloghatDate) { it.plusDays(1) }
            .takeWhile { it.isBefore(startPrayingDate) }
            .map { QazoCalendarEntity(qazoDate = it.format(DATE_FMT)) }
            .toList()
        if (qazoDays.isNotEmpty()) {
            qazoCalendarDao.insertCalendarDaysForce(qazoDays)
        }

        // 🟢 ADO zonasi — har doim MAJBURIY yashil
        val adoDays = generateSequence(startPrayingDate) { it.plusDays(1) }
            .takeWhile { it.isBefore(today) }
            .map {
                QazoCalendarEntity(
                    qazoDate = it.format(DATE_FMT),
                    bomdod = 1, peshin = 1, asr = 1, shom = 1, xufton = 1, vitr = 1,
                ).recalculateReadCount()
            }
            .toList()
        if (adoDays.isNotEmpty()) {
            qazoCalendarDao.insertCalendarDaysForce(adoDays)
        }
        qazoCalendarDao.insertCalendarDaysIfAbsent(
            listOf(QazoCalendarEntity(qazoDate = today.format(DATE_FMT)))
        )
    }
}
