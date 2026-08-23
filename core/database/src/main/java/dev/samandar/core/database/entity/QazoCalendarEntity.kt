package dev.samandar.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.samandar.core.model.NamozType

@Entity(tableName = "qazo_calendar")
data class QazoCalendarEntity(
    @PrimaryKey
    @ColumnInfo(name = "qazo_date")
    val qazoDate: String,

    @ColumnInfo(name = "bomdod") val bomdod: Int = 0,
    @ColumnInfo(name = "peshin") val peshin: Int = 0,
    @ColumnInfo(name = "asr")    val asr:    Int = 0,
    @ColumnInfo(name = "shom")   val shom:   Int = 0,
    @ColumnInfo(name = "xufton") val xufton: Int = 0,
    @ColumnInfo(name = "vitr")   val vitr:   Int = 0,

    @ColumnInfo(name = "read_count")
    val readCount: Int = 0,
) {
    // Yagona haqiqat manbai — boshqa joyda extension sifatida takrorlanmaydi
    fun recalculateReadCount(): QazoCalendarEntity =
        copy(readCount = bomdod + peshin + asr + shom + xufton + vitr)

    fun getDayStatus(): QazoDayStatus = when {
        readCount <= 0 -> QazoDayStatus.NOT_READ
        readCount >= 6 -> QazoDayStatus.FULLY_READ
        else           -> QazoDayStatus.PARTIAL
    }

    fun updatedWith(type: NamozType, increment: Boolean): QazoCalendarEntity {
        val delta = if (increment) 1 else -1
        return when (type) {
            NamozType.BOMDOD -> copy(bomdod = (bomdod + delta).coerceIn(0, 1))
            NamozType.PESHIN -> copy(peshin = (peshin + delta).coerceIn(0, 1))
            NamozType.ASR    -> copy(asr    = (asr    + delta).coerceIn(0, 1))
            NamozType.SHOM   -> copy(shom   = (shom   + delta).coerceIn(0, 1))
            NamozType.XUFTON -> copy(xufton = (xufton + delta).coerceIn(0, 1))
            NamozType.VITR   -> copy(vitr   = (vitr   + delta).coerceIn(0, 1))
        }.recalculateReadCount() // Har doim shu yerda hisob yangilanadi
    }
}

enum class QazoDayStatus { NOT_APPLICABLE,NOT_READ, PARTIAL, FULLY_READ }