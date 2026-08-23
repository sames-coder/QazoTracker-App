package dev.samandar.calendar.domain.repository

import dev.samandar.calendar.domain.model.CalendarDay
import dev.samandar.core.database.entity.QazoCalendarEntity
import dev.samandar.core.model.NamozType
import kotlinx.coroutines.flow.Flow


interface CalendarRepository {

    /** Berilgan yil uchun barcha kunlarni oqim sifatida qaytaradi */
    fun getCalendarDays(year: String): Flow<List<CalendarDay>>

    /** Tanlangan kun uchun batafsil ma'lumot */
    suspend fun getDayDetails(date: String): QazoCalendarEntity?

    /**
     * GAP-FREE FIFO tekshiruvi.
     * Berilgan sana va namoz turi uchun qo'shish mumkinmi?
     * Qo'shish uchun: undan oldingi barcha kunlar to'liq bo'lishi shart.
     */
    suspend fun canMarkPrayer(type: NamozType, targetDate: String, startDate: String): Boolean

    /**
     * Berilgan namoz turi va sanada qo'shadi.
     * Gap-free tekshiruvi o'tgan bo'lsa chaqiriladi.
     */
    suspend fun markPrayerForDate(
        type: NamozType,
        targetDate: String,
    )
}
