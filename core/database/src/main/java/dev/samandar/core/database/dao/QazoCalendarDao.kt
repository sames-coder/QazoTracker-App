package dev.samandar.core.database.dao

import androidx.room.*
import androidx.sqlite.db.SimpleSQLiteQuery
import dev.samandar.core.database.entity.QazoCalendarEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QazoCalendarDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCalendarDays(days: List<QazoCalendarEntity>)

    @Query("SELECT * FROM qazo_calendar WHERE qazo_date LIKE :yearMonth ORDER BY qazo_date ASC")
    fun getCalendarMonthFlow(yearMonth: String): Flow<List<QazoCalendarEntity>>

    /**
     * ISO-8601 (`yyyy-MM-dd`) dates lexical tartibda ham vaqt tartibida ham
     * bir xil bo'ladi. Shuning uchun bu range so'rovi `qazo_date` primary-key
     * indeksidan foydalanadi; `LIKE 'yyyy-%'` esa katta jadvalda scan qilishga
     * majbur qilishi mumkin.
     */
    @Query(
        "SELECT * FROM qazo_calendar " +
            "WHERE qazo_date >= :startDateInclusive " +
            "AND qazo_date < :endDateExclusive " +
            "ORDER BY qazo_date ASC"
    )
    fun getCalendarDaysInRangeFlow(
        startDateInclusive: String,
        endDateExclusive: String,
    ): Flow<List<QazoCalendarEntity>>

    @Query("SELECT * FROM qazo_calendar WHERE qazo_date = :date LIMIT 1")
    suspend fun getCalendarDay(date: String): QazoCalendarEntity?

    @Update
    suspend fun updateCalendarDay(day: QazoCalendarEntity)

    // RawQuery — dinamik ustun nomi uchun (FIFO / Gap check)
    @RawQuery
    suspend fun rawQuery(query: SimpleSQLiteQuery): QazoCalendarEntity?

    @RawQuery
    suspend fun rawQueryCount(query: SimpleSQLiteQuery): Int

    /**
     * FIFO: balog'at sanasidan birinchi bo'sh kunni topadi.
     */
    suspend fun findOldestUnreadDay(
        namozColumn: String,
        startDate: String,
    ): QazoCalendarEntity? = rawQuery(
        SimpleSQLiteQuery(
            "SELECT * FROM qazo_calendar " +
                    "WHERE $namozColumn = 0 AND qazo_date >= ? " +
                    "ORDER BY qazo_date ASC LIMIT 1",
            arrayOf(startDate)
        )
    )

    /**
     * Gap-free tekshiruvi:
     * startDate <= date < beforeDate oraliqda bu namoz uchun
     * 0 bo'lgan kun bormi? Bor bo'lsa GAP mavjud → ruxsat yo'q.
     */
    suspend fun hasGapBefore(
        namozColumn: String,
        beforeDate: String,
        startDate: String,
    ): Boolean {
        val count = rawQueryCount(
            SimpleSQLiteQuery(
                "SELECT COUNT(*) FROM qazo_calendar " +
                        "WHERE $namozColumn = 0 " +
                        "AND qazo_date >= ? " +
                        "AND qazo_date < ?",
                arrayOf(startDate, beforeDate)
            )
        )
        return count > 0
    }

    @Query("SELECT qazo_date FROM qazo_calendar ORDER BY qazo_date ASC LIMIT 1")
    suspend fun findAbsoluteOldestDay(): String?

    @Query("SELECT SUM(read_count) FROM qazo_calendar WHERE qazo_date LIKE :yearMonth")
    suspend fun getMonthlyReadCount(yearMonth: String): Int?


    // Mavjud insertCalendarDays (REPLACE) yonida:
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCalendarDaysIfAbsent(days: List<QazoCalendarEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendarDaysForce(days: List<QazoCalendarEntity>)

    @Query("SELECT * FROM qazo_calendar ORDER BY qazo_date ASC")
    suspend fun getAllCalendarDays(): List<QazoCalendarEntity>

    @Query("DELETE FROM qazo_calendar")
    suspend fun clearAll()




    // ✅ YANGI: haftalik statistika kartasi uchun — Mon..Sun oralig'ini bir so'rovda oladi.
    // getCalendarMonthFlow oy chegarasidan oshib ketgan haftalarda (masalan hafta
    // bir oyning oxiri va keyingi oyning boshiga to'g'ri kelsa) ishlamas edi, shu
    // sabab BETWEEN asosidagi alohida query zarur bo'ldi.
    @Query("SELECT * FROM qazo_calendar WHERE qazo_date BETWEEN :startDate AND :endDate ORDER BY qazo_date ASC")
    fun getCalendarDaysBetweenFlow(startDate: String, endDate: String): Flow<List<QazoCalendarEntity>>



    /**
     * ✅ YANGI: eng qadimgi hali TO'LIQ yopilmagan kun (read_count < 6).
     * Bu — oylik statistika kartasi uchun "hozir qaysi oy ustida ishlanmoqda"
     * degan savolga javob beradi. Flow bo'lgani uchun foydalanuvchi checklist
     * orqali qazo belgilasa, natija reaktiv yangilanadi — va agar shu bilan
     * oy to'liq yopilsa, focus avtomatik keyingi oyga siljiydi.
     */
    @Query("SELECT qazo_date FROM qazo_calendar WHERE read_count < 6 ORDER BY qazo_date ASC LIMIT 1")
    fun observeEarliestIncompleteDateFlow(): Flow<String?>
}
