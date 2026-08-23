package dev.samandar.core.model


data class QazoProgress(
    val namozType: NamozType,
    val totalNeeded: Int,    // Jami o'qilishi kerak bo'lgan qazolar soni
    val totalDone: Int,      // Shu kungacha o'qilgan (qaytarilgan) qazolar
    val updatedAt: Long = System.currentTimeMillis(),
    val dailyTarget: Int = 0 ,

    val isTodayDone: Boolean = false,
) {
    // Qolib ketganlar soni (Eski remainingNumber o'rniga dynamic hisoblanadi)
    val remainingNumber: Int get() = totalNeeded - totalDone

    // Bajarilish foizi (0..100f) -> Grafiklar va Progress bar uchun tayyor qiymat
    val progressPercent: Float
        get() = if (totalNeeded == 0) 100f else (totalDone.toFloat() / totalNeeded * 100f)
}