package dev.samandar.work.workmanager

import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId

object MidnightSchedulerHelper {
    /**
     * Hozirgi vaqtdan boshlab eng yaqin tungi 00:00 gacha bo'lgan vaqt farqini daqiqada hisoblaydi.
     */
    fun calculateDelayToMidnight(): Long {
        val uzbZone = ZoneId.of("Asia/Tashkent")
        val now = LocalDateTime.now(uzbZone)

        // Ertangi kungi soat 00:00:00 vaqti olinadi
        val midnight = now.plusDays(1)
            .withHour(0)
            .withMinute(0)
            .withSecond(0)
            .withNano(0)

        return Duration.between(now, midnight).toMinutes()
    }
}