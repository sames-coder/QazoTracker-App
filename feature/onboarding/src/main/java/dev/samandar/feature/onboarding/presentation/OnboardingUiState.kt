package dev.samandar.feature.onboarding.presentation

import dev.samandar.core.model.QazoProgress
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class OnboardingUiState(

    // ── NAVIGATION ───────────────────────────────────────────────────────────
    // 1: Intro, 2: Profil, 3: Aniqlashtiruvchi savollar + Reja, 4: Natija
    val currentStep: Int = 1,
    val totalSteps: Int = 4,

    // ── STEP 2: ASOSIY PROFIL ───────────────────────────────────────────────
    val name: String = "",
    val isMale: Boolean = true,
    val birthDate: LocalDate? = null,
    val baloghatDate: LocalDate? = null,
    val startPrayingDate: LocalDate? = null,

    val nameError: String? = null,
    val birthDateError: String? = null,
    val baloghatDateError: String? = null,
    val startPrayingDateError: String? = null,

    // ── STEP 3: UZILISHLAR VA OLDINGI QAZOLAR (Ikkala jins uchun umumiy) ────
    /** Namozni boshlagandan keyin (startPrayingDate dan hozirgacha) tashlab qo'yilgan davr bormi? */
    val hasInterruption: Boolean = false,
    val interruptionYears: Int = 0,
    val interruptionMonths: Int = 0,

    /** Ilovadan oldin allaqachon o'qib bo'lingan qazolar soni (kunlarda) */
    val preAppQazoDays: Int = 0,

    // ── STEP 3: FAQAT AYOLLAR UCHUN ─────────────────────────────────────────
    /** Qazo davriga to'g'ri kelgan hayz/nifos sababli namoz vojib bo'lmagan jami kunlar. */
    val excusedPrayerDays: Int = 0,

    // ── STEP 3: KUNLIK MAQSAD ───────────────────────────────────────────────
    val dailyTarget: Int = 1,

    // ── CALCULATED RESULTS (Step 4) ──────────────────────────────────────────
    val calculatedQazoList: List<QazoProgress> = emptyList(),

    // ── ASYNC STATE ──────────────────────────────────────────────────────────
    val isLoading: Boolean = false,
    val isSaveSuccess: Boolean = false,
    val saveError: String? = null,
    val isDriveRestoreInProgress: Boolean = false,
    val restoreDialog: RestoreDialog? = null,
) {
    // ── DERIVED (COMPUTED) PROPERTIES ────────────────────────────────────────

    val totalQazoDays: Int
        get() = calculatedQazoList.firstOrNull()?.totalNeeded ?: 0

    val totalQazoCount: Int
        get() = totalQazoDays * calculatedQazoList.size

    /** Balog'atdan namoz boshlashgacha o'tgan to'liq yillar soni (natija kartasi uchun) */
    val qazoPeriodYears: Int
        get() {
            val start = baloghatDate ?: return 0
            val end = startPrayingDate ?: return 0
            return ChronoUnit.YEARS.between(start, end).toInt().coerceAtLeast(0)
        }

    /** Balog'atdan namoz boshlashgacha o'tgan aniq kunlar soni — asosiy qazo davri manbasi */
    val qazoPeriodDays: Long
        get() {
            val start = baloghatDate ?: return 0L
            val end = startPrayingDate ?: return 0L
            return ChronoUnit.DAYS.between(start, end).coerceAtLeast(0L)
        }

    /** Uzilish davri — yillar va oylardan umumiy kunlarga o'girilgan (taxminiy, 30 kun/oy) */
    val interruptionDays: Long
        get() {
            if (!hasInterruption) return 0L
            return (interruptionYears * 365L) + (interruptionMonths * 30L)
        }

    val isStep2Complete: Boolean
        get() = name.isNotBlank() &&
                birthDate != null &&
                baloghatDate != null &&
                startPrayingDate != null

    /** Step 3 uchun — manfiy yoki mantiqsiz qiymatlarni oldindan aniqlash. */
    val isStep3Valid: Boolean
        get() = dailyTarget in 1..3 &&
                preAppQazoDays >= 0 &&
                (!hasInterruption || interruptionYears >= 0 && interruptionMonths in 0..11) &&
                (isMale || excusedPrayerDays >= 0)
}

data class RestoreDialog(
    val title: String,
    val message: String,
    val canTryAnotherAccount: Boolean,
)
