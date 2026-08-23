package dev.samandar.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "streak")
data class StreakEntity(
    @PrimaryKey
    val id: Int = 1, // Har doim 1 bo'lib qoladi, single row kafolatlanadi

    @ColumnInfo(name = "current_streak")
    val currentStreak: Int = 0, // Hozirgi ketma-ket davom etayotgan kunlar

    @ColumnInfo(name = "longest_streak")
    val longest_streak: Int = 0, // Foydalanuvchining shaxsiy rekordi (Motivatsiya uchun)

    @ColumnInfo(name = "last_completed_date")
    val lastCompletedDate: String = "", // Oxirgi marta kunlik reja to'liq bajarilgan sana -> "2026-06-07"

    @ColumnInfo(name = "is_streak_active")
    val isStreakActive: Boolean = false // DashboardHeader dagi yonayotgan olov yoki muzlagan belgi uchun
)