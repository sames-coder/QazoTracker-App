package dev.samandar.core.database.calculation

import dev.samandar.core.model.NamozType
import dev.samandar.core.model.QazoProgress
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Qazo kunlarini namoz qoidalariga asosan hisoblovchi, sof (side-effect'siz) xizmat.
 *
 * ⚠️ MODUL JOYLASHUVI: bu klass `core:database` ichida turadi — `feature:onboarding`da
 * EMAS. `QazoRepository` (shu modul ichida) va `feature:onboarding`dagi
 * `CalculateQazoUseCase` (yuqori qatlam sifatida `core:database`ga bog'liq bo'lgani
 * uchun) ikkalasi ham shu yerdan foydalanadi. Bu klassni qaytadan `feature:onboarding`ga
 * ko'chirmang — aks holda `core:database → feature:onboarding → core:database`
 * circular dependency qaytadan paydo bo'ladi.
 *
 * ════════════════════════════════════════════════════════
 *  NAMOZ QOIDASI (Hanafiy mazhabi asosida, ilova qabul qilgan talqin):
 * ════════════════════════════════════════════════════════
 *  • Farz namozlar: Bomdod, Peshin, Asr, Shom, Xufton — 5 ta, Vitr alohida => 6 [NamozType].
 *  • Qazo davri = balog'atdan namoz boshlashgacha bo'lgan ANIQ KUNLAR SONI
 *    (ChronoUnit.DAYS.between) — kabisa va oy/kun farqlari avtomatik to'g'ri hisoblanadi.
 *  • Bu davrga foydalanuvchi bergan UZILISH davri qo'shiladi.
 *  • Hayz yoki nifos davrida namoz farz bo'lmaydi. Shuning uchun foydalanuvchi
 *    bildirgan uzrli kunlar BARCHA namoz turlaridan ayiriladi. Hanafiy mazhabida
 *    Vitr odatiy o'tkazib yuborilganda qazo qilinadi, lekin hayz/nifos paytida
 *    unga ham qazo yo'q.
 *  • Ilovadan oldin allaqachon o'qib qo'yilgan qazo kunlari har bir namoz turidan
 *    bir xilda ayiriladi.
 * ════════════════════════════════════════════════════════
 */
@Singleton
class QazoCalculator @Inject constructor() {

    fun calculate(input: OnboardingInput): List<QazoProgress> {
        val now = System.currentTimeMillis()
        val totalDays = calculateBaseQazoDays(input)

        val excusedDays = if (input.isMale) 0 else input.excusedPrayerDays
            .coerceIn(0, totalDays)
        val outstandingDays = (totalDays - excusedDays - input.preAppQazoDays.coerceAtLeast(0))
            .coerceAtLeast(0)

        return NamozType.entries.map { type ->

            QazoProgress(
                namozType = type,
                totalNeeded = outstandingDays,
                totalDone = 0,
                updatedAt = now,
                dailyTarget = input.dailyTarget.coerceIn(1, 3),
            )
        }
    }

    /** Balog'at → namoz boshlash oralig'i + uzilish davri, kunlarda. */
    fun calculateBaseQazoDays(input: OnboardingInput): Int {
        val basePeriodDays = ChronoUnit.DAYS
            .between(input.baloghatDate, input.startPrayingDate)
            .toInt()
            .coerceAtLeast(0)
        return basePeriodDays + input.interruptionDays.coerceAtLeast(0L).toInt()
    }

}
