package dev.samandar.calendar.domain.model

import dev.samandar.core.database.entity.QazoDayStatus
import java.time.LocalDate

/**
 * Tanlangan yil uchun UI'ga kerak bo'ladigan tayyor statistika.
 *
 * Padding, balog'atdan oldingi va kelajak kunlari hisobga olinmaydi. Shu bilan
 * yillik banner har bir recomposition'da yuzlab kunlarni qayta filter qilmaydi.
 */
data class CalendarYearSummary(
    val trackedDays: Int = 0,
    val fullyReadDays: Int = 0,
    val partiallyReadDays: Int = 0,
    val unreadDays: Int = 0,
) {
    val completionFraction: Float
        get() = if (trackedDays == 0) 0f else fullyReadDays.toFloat() / trackedDays

    companion object {
        fun from(days: Iterable<CalendarDay>, today: LocalDate): CalendarYearSummary {
            var tracked = 0
            var fullyRead = 0
            var partiallyRead = 0
            var unread = 0

            days.forEach { day ->
                if (day.isPadding || day.date.isAfter(today) || day.status == QazoDayStatus.NOT_APPLICABLE) {
                    return@forEach
                }

                tracked += 1
                when (day.status) {
                    QazoDayStatus.FULLY_READ -> fullyRead += 1
                    QazoDayStatus.PARTIAL -> partiallyRead += 1
                    QazoDayStatus.NOT_READ -> unread += 1
                    QazoDayStatus.NOT_APPLICABLE -> Unit
                }
            }

            return CalendarYearSummary(
                trackedDays = tracked,
                fullyReadDays = fullyRead,
                partiallyReadDays = partiallyRead,
                unreadDays = unread,
            )
        }
    }
}
