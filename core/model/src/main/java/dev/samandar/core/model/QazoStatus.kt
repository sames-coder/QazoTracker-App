package dev.samandar.core.model

data class QazoStatus(
    val totalDays: Int,       // Barcha 6 ta namozning jami qazo kunlari yig'indisi
    val remainingDays: Int,   // Jami qolgan kunlar soni
) {
    // Jami o'qib bo'lingan kunlar soni
    val totalDoneDays: Int get() = totalDays - remainingDays

    // Umumiy progress foizi
    val totalProgressPercent: Float
        get() = if (totalDays == 0) 100f else (totalDoneDays.toFloat() / totalDays * 100f)
}
