package dev.samandar.core.database.dao

import androidx.room.*
import dev.samandar.core.database.entity.QazoCalendarEntity
import dev.samandar.core.database.entity.QazoLogEntity
import dev.samandar.core.database.entity.StreakEntity
import dev.samandar.core.model.NamozType
import kotlinx.coroutines.flow.Flow

@Dao
interface QazoLogAndStreakDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLog(log: QazoLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<QazoLogEntity>)

    @Query("SELECT * FROM qazo_logs ORDER BY id ASC")
    suspend fun getAllLogs(): List<QazoLogEntity>

    @Query("DELETE FROM qazo_logs")
    suspend fun clearLogs()


    @Query("""
    SELECT * FROM qazo_logs 
    WHERE log_date BETWEEN :startDate AND :endDate 
    ORDER BY log_date ASC, id ASC
""")
    fun getLogsBetweenDates(startDate: String, endDate: String): Flow<List<QazoLogEntity>>

    // ── STREAK MANTIG'I ───────────────────────────────────────────────────────

    @Query("SELECT * FROM streak WHERE id = 1 LIMIT 1")
    suspend fun getStreak(): StreakEntity?

    @Query("SELECT * FROM streak WHERE id = 1 LIMIT 1")
    fun observeStreakFlow(): Flow<StreakEntity?> // suspend emas!

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateStreak(streak: StreakEntity)

    @Query("DELETE FROM streak")
    suspend fun clearStreak()

    // ── ENG ASOSIY ATOMIK TRANZAKSIYA (BOSHIDAN YOKI OXIRIDAN O'QISH) ───────────

    @Transaction
    suspend fun executeQazoIncrement(
        type: NamozType,
        todayDate: String,
        targetQazoDate: String,
        calendarDay: QazoCalendarEntity,
        qazoDao: QazoDao,
        calendarDao: QazoCalendarDao
    ) {
        // 1. Umumiy balandagi read_days ni 1 taga oshiramiz
        qazoDao.incrementReadDays(type)

        // 2. Kalendar jadvalida o'sha maqsadli kunning o'qilganlik holatini yangilaymiz
        calendarDao.updateCalendarDay(calendarDay)

        // 3. Amallar tarixiga (Log) unikal satr qo'shamiz (targetQazoDate ni eslab qoladi!)
        insertLog(
            QazoLogEntity(
                namozType = type,
                amount = 1,
                logDate = todayDate,
                targetQazoDate = targetQazoDate
            )
        )
    }

    // ── UNDO (XATOLIKNI ORQAGA KAYTARISH) TRANZAKSIYASI ─────────────────────────

    @Transaction
    suspend fun executeQazoUndo(
        logId: Long,
        type: NamozType,
        targetQazoDate: String,
        calendarDay: QazoCalendarEntity,
        qazoDao: QazoDao,
        calendarDao: QazoCalendarDao
    ) {
        // 1. Logdan o'sha xato yozilgan satrni o'chiramiz (Yoki amount = -1 li yangi log qo'shamiz)
        // Bu yerda o'chirish yoki miqdorini yangilash mantiqi:
        qazoDao.decrementReadDays(type)
        calendarDao.updateCalendarDay(calendarDay)

        // Logga undo harakati sifatida yozib qo'yamiz
        insertLog(
            QazoLogEntity(
                namozType = type,
                amount = -1,
                logDate = calendarDay.qazoDate,
                targetQazoDate = targetQazoDate
            )
        )
    }
}
