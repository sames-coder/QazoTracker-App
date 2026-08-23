package dev.samandar.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.samandar.core.model.NamozType

@Entity(tableName = "qazo_logs")
data class QazoLogEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "namoz_type")
    val namozType: NamozType,

    @ColumnInfo(name = "amount")
    val amount: Int, // +1 o'qildi, -1 xatolik sababli orqaga qaytarildi (Undo)

    @ColumnInfo(name = "log_date")
    val logDate: String, // Harakat sodir bo'lgan real sana: "2026-06-07" -> Statistika guruhlash uchun

    @ColumnInfo(name = "target_qazo_date")
    val targetQazoDate: String, // SIZ AYTGAN LOGIKA: Aynan qaysi kungi namoz o'qildi ("2020-01-01")

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)