package dev.samandar.core.database.dao

import androidx.room.*
import dev.samandar.core.database.entity.QazoEntity
import dev.samandar.core.model.NamozType
import kotlinx.coroutines.flow.Flow

@Dao
interface QazoDao {

    @Query("SELECT * FROM qazo_namozlari ORDER BY namoz_type ASC")
    fun getAllQazoFlow(): Flow<List<QazoEntity>>

    /** Backup uchun reaktiv bo'lmagan to'liq nusxa. */
    @Query("SELECT * FROM qazo_namozlari ORDER BY namoz_type ASC")
    suspend fun getAllQazos(): List<QazoEntity>

    @Query("SELECT * FROM qazo_namozlari WHERE namoz_type = :type LIMIT 1")
    suspend fun getByType(type: NamozType): QazoEntity?

    @Query("SELECT SUM(MAX(0, total_days - read_days)) FROM qazo_namozlari")
    fun observeTotalRemaining(): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQazoList(list: List<QazoEntity>)

    @Query("DELETE FROM qazo_namozlari")
    suspend fun clearAll()

    // ── KUNLIK REJA (CHECKLIST) MANTIG'I ──────────────────────────────────────

    @Query("UPDATE qazo_namozlari SET is_today_done = :isDone, updated_at = :timestamp WHERE namoz_type = :type")
    suspend fun updateTodayChecklistStatus(type: NamozType, isDone: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE qazo_namozlari SET is_today_done = 0, updated_at = :timestamp")
    suspend fun resetTodayStatusAll(timestamp: Long = System.currentTimeMillis())

    // ── MIDNIGHT SYNC (YARIM TUNDA FARZLARNI QAZOGA O'TKAZISH) ─────────────────

    @Query("UPDATE qazo_namozlari SET total_days = total_days + 1, updated_at = :timestamp WHERE is_today_done = 0")
    suspend fun incrementTotalDaysForUncollected(timestamp: Long)

    @Transaction
    suspend fun runDailyMidnightSync() {
        val now = System.currentTimeMillis()
        incrementTotalDaysForUncollected(now)
        resetTodayStatusAll(now)
    }

    // ── DIGAR O'ZGARISHLAR UCHUN HELPERS ──────────────────────────────────────

    @Query("UPDATE qazo_namozlari SET read_days = MIN(total_days, read_days + 1), updated_at = :timestamp WHERE namoz_type = :type")
    suspend fun incrementReadDays(type: NamozType, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE qazo_namozlari SET read_days = MAX(0, read_days - 1), updated_at = :timestamp WHERE namoz_type = :type")
    suspend fun decrementReadDays(type: NamozType, timestamp: Long = System.currentTimeMillis())


    @Query("""
        SELECT COUNT(*) 
        FROM qazo_logs 
        WHERE log_date = :dateStr AND amount > 0
    """)
    fun observeTodayCompleted(dateStr: String): Flow<Int>
}
