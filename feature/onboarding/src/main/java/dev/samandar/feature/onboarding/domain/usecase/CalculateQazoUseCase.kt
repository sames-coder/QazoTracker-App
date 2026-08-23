package dev.samandar.feature.onboarding.domain.usecase

import dev.samandar.core.model.NamozType
import dev.samandar.core.model.QazoProgress
import dev.samandar.feature.onboarding.domain.model.OnboardingInput
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Qazo kunlarini namoz qoidalariga asosan hisoblaydi.
 *
 * ════════════════════════════════════════════════════════
 *  NAMOZ QOIDASI (Hanafiy mazhabi asosida):
 * ════════════════════════════════════════════════════════
 *  • Farz namozlar: Bomdod, Peshin, Asr, Shom, Xufton — 5 ta.
 *  • Vitr namozi alohida hisoblanadi => Jami 6 ta [NamozType].
 *
 *  • Qazo davri = balog'at sanasidan namoz o'qishni boshlagan sanagacha
 *    bo'lgan ANIQ KUNLAR SONI (ChronoUnit.DAYS.between). Bu yil-asosli
 *    hisobdan (365/366 taxminiy) farqli — kabisa yillari va sana ichidagi
 *    oy/kun farqi avtomatik to'g'ri hisoblanadi, taxminga hojat yo'q.
 *
 *  • Hayz/nifos kunlari:
 *    - Ayollar uchun o'rtacha hayz = oyiga 7 kun => yiliga ~84 kun.
 *    - Bomdod, Peshin, Asr, Xufton hayz kunlari ham qazo qilinadi.
 *    - Shom va Vitr hayz kunlarida o'qilmaydi va qazo ham qilinmaydi.
 * ════════════════════════════════════════════════════════
 */
class CalculateQazoUseCase @Inject constructor() {

    fun execute(input: OnboardingInput): List<QazoProgress> {
        val totalQazoDays = ChronoUnit.DAYS
            .between(input.baloghatDate, input.startPrayingDate)
            .toInt()
            .coerceAtLeast(0)

        val now = System.currentTimeMillis()
        return NamozType.entries.map { type ->
            val adjustedDays = if (!input.isMale) {
                applyHayzDeduction(totalQazoDays, type)
            } else {
                totalQazoDays
            }
            QazoProgress(
                namozType = type,
                totalNeeded = adjustedDays,
                totalDone = 0,
                updatedAt = now,
            )
        }
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────

    /**
     * Ayollar uchun hayz korreksiyasi.
     *
     * Hanafiy fiqhi bo'yicha:
     *  - Shom va Vitr: hayz kunlari qazo qilinmaydi.
     *  - Qolgan 4 namoz: hayz kunlari ham qazo qilinadi.
     *
     * O'rtacha oyiga 7 kun hayz => yiliga ~84 kun.
     * hayzDays = totalDays * 84 / 365 — nisbat avvalgi yil-asosli
     * versiya bilan bir xil, faqat manba endi aniq kunlar soni.
     */
    private fun applyHayzDeduction(totalDays: Int, type: NamozType): Int {
        val hayzDays = totalDays * AVERAGE_HAYZ_DAYS_PER_YEAR / DAYS_IN_YEAR
        return when (type) {
            NamozType.SHOM, NamozType.VITR -> (totalDays - hayzDays).coerceAtLeast(0)
            else -> totalDays
        }
    }

    companion object {
        private const val AVERAGE_HAYZ_DAYS_PER_YEAR = 84
        private const val DAYS_IN_YEAR = 365
    }
}