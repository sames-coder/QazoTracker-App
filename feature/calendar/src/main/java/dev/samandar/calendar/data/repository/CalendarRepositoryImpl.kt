package dev.samandar.calendar.data.repository

import dev.samandar.calendar.domain.model.CalendarDay
import dev.samandar.calendar.domain.repository.CalendarRepository
import dev.samandar.core.database.dao.QazoCalendarDao
import dev.samandar.core.database.entity.QazoCalendarEntity
import dev.samandar.core.model.NamozType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

// ─────────────────────────────────────────────────────────────────────────────
// DOMAIN LAYER
// ─────────────────────────────────────────────────────────────────────────────

@Singleton
class CalendarRepositoryImpl @Inject constructor(
    private val calendarDao: QazoCalendarDao,
) : CalendarRepository {

    override fun getCalendarDays(year: Int): Flow<List<CalendarDay>> {
        val yearStart = LocalDate.of(year, 1, 1)
        val nextYearStart = yearStart.plusYears(1)

        return calendarDao.getCalendarDaysInRangeFlow(
            startDateInclusive = yearStart.toString(),
            endDateExclusive = nextYearStart.toString(),
        ).map { entities ->
            // Room I/O allaqachon Room executorida bajariladi. Entity -> domain
            // mapping esa UI state bilan birga main threadga qaytmasligi uchun
            // CPU dispatcherda amalga oshiriladi.
            withContext(Dispatchers.Default) {
                entities.mapNotNull { it.toCalendarDayOrNull() }
            }
        }
    }

    override suspend fun getDayDetails(date: String): QazoCalendarEntity? =
        calendarDao.getCalendarDay(date)

    /**
     * Gap-free FIFO tekshiruvi:
     * Berilgan targetDate gacha bo'lgan barcha kunlarda
     * aynan SHU namoz turi bo'sh (= 0) bo'lmasligi kerak.
     *
     * Ya'ni: agar 3-yanvar bomdod qo'shmoqchi bo'lsa,
     * 1-yanvar va 2-yanvar bomdodlari allaqachon 1 bo'lishi kerak.
     */
    override suspend fun canMarkPrayer(
        type: NamozType,
        targetDate: String,
        startDate: String,
    ): Boolean {
        val column = type.name.lowercase()
        // startDate dan targetDate gacha (targetDate ni O'Z ICHIGA OLMAY)
        // birorta ham bo'sh kun bor bo'lsa — ruxsat yo'q
        val gapExists = calendarDao.hasGapBefore(
            namozColumn = column,
            beforeDate = targetDate,
            startDate = startDate,
        )
        return !gapExists
    }

    override suspend fun markPrayerForDate(type: NamozType, targetDate: String) {
        val day = calendarDao.getCalendarDay(targetDate) ?: return
        val updated = day.updatedWith(type, increment = true)
        calendarDao.updateCalendarDay(updated)
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private fun QazoCalendarEntity.toCalendarDayOrNull(): CalendarDay? {
        val date = runCatching { LocalDate.parse(qazoDate) }.getOrNull() ?: return null
        return CalendarDay(
            date = date,
            status = getDayStatus(),
            bomdod = bomdod,
            peshin = peshin,
            asr = asr,
            shom = shom,
            xufton = xufton,
            vitr = vitr,
        )
    }
}
