package dev.samandar.calendar.data.repository

import dev.samandar.calendar.domain.model.CalendarDay
import dev.samandar.calendar.domain.repository.CalendarRepository
import dev.samandar.core.database.dao.QazoCalendarDao
import dev.samandar.core.database.entity.QazoCalendarEntity
import dev.samandar.core.model.NamozType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeParseException
import javax.inject.Inject
import javax.inject.Singleton

// ─────────────────────────────────────────────────────────────────────────────
// DOMAIN LAYER
// ─────────────────────────────────────────────────────────────────────────────

private const val DATE_PATTERN = "yyyy-MM-dd"

@Singleton
class CalendarRepositoryImpl @Inject constructor(
    private val calendarDao: QazoCalendarDao,
) : CalendarRepository {

    override fun getCalendarDays(year: String): Flow<List<CalendarDay>> =
        calendarDao.getCalendarMonthFlow("$year-%").map { entities ->
            entities.map { it.toCalendarDay() }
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

    private fun QazoCalendarEntity.toCalendarDay(): CalendarDay {
        val date = try {
            LocalDate.parse(qazoDate)
        } catch (e: DateTimeParseException) {
            LocalDate.now()
        }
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