package dev.samandar.calendar.domain.model

import dev.samandar.core.database.entity.QazoDayStatus
import java.time.LocalDate

data class CalendarDay(
    val date: LocalDate,
    val status: QazoDayStatus,
    val isPadding: Boolean = false,
    // Qaysi namozlar o'qilgan — DayDetails sheet uchun
    val bomdod: Int = 0,
    val peshin: Int = 0,
    val asr:    Int = 0,
    val shom:   Int = 0,
    val xufton: Int = 0,
    val vitr:   Int = 0,
)
