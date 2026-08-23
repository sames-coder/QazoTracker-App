package dev.samandar.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.samandar.core.model.NamozType

@Entity(tableName = "qazo_namozlari")
data class QazoEntity(
    @PrimaryKey
    @ColumnInfo(name = "namoz_type")
    val namozType: NamozType,

    @ColumnInfo(name = "total_days")
    val totalDays: Int, // Onboarding'da hisoblangan jami qazo kunlari soni

    @ColumnInfo(name = "read_days")
    val readDays: Int = 0, // Shu vaqtgacha jami o'qilgan qazo kunlari soni

    @ColumnInfo(name = "daily_target")
    val dailyTarget: Int = 1, // Foydalanuvchi kuniga nechta o'qimoqchi

    @ColumnInfo(name = "is_today_done")
    val isTodayDone: Boolean = false, // Bugungi kunlik reja bajarildimi

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
) {
    // UI uchun qulay extension: qolgan qazo kunlari soni
    val remainingDays: Int get() = (totalDays - readDays).coerceAtLeast(0)
}