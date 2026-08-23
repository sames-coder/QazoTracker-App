package dev.samandar.feature.onboarding.presentation

import dev.samandar.core.model.QazoProgress
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Onboarding ekranining yagona holat modeli.
 *
 * Sanalar String emas, LocalDate? — bu "1998" kabi noaniq yil o'rniga
 * aniq kun/oy/yil ma'lumotini saqlaydi, qazo hisob-kitobi bir necha yuz
 * kunlik xatoga yo'l qo'ymaydi.
 *
 * [isBaloghatManuallySet] — foydalanuvchi balog'at sanasini o'zi tanlab
 * o'zgartirganini bildiradi. Agar false bo'lsa, tug'ilgan sana yoki jins
 * o'zgarganda balog'at sanasi avtomatik qayta hisoblanadi (taklif rejimi).
 */
data class OnboardingUiState(

    // ── NAVIGATION ───────────────────────────────────────────────────────────
    val currentStep: Int = 1,

    // ── USER INPUTS ──────────────────────────────────────────────────────────
    val name: String = "",
    val isMale: Boolean = true,
    val birthDate: LocalDate? = null,
    val baloghatDate: LocalDate? = null,
    val startPrayingDate: LocalDate? = null,
    val isBaloghatManuallySet: Boolean = false,
    val dailyTarget: Int = 1,

    // ── VALIDATION ERRORS ────────────────────────────────────────────────────
    val nameError: String? = null,
    val birthDateError: String? = null,
    val baloghatDateError: String? = null,
    val startPrayingDateError: String? = null,

    // ── CALCULATED RESULTS (Step 3) ──────────────────────────────────────────
    val calculatedQazoList: List<QazoProgress> = emptyList(),

    // ── ASYNC STATE ──────────────────────────────────────────────────────────
    val isLoading: Boolean = false,
    val isSaveSuccess: Boolean = false,
) {
    // ── DERIVED (COMPUTED) PROPERTIES ────────────────────────────────────────

    val totalQazoDays: Int
        get() = calculatedQazoList.firstOrNull()?.totalNeeded ?: 0

    val totalQazoCount: Int
        get() = totalQazoDays * calculatedQazoList.size

    /** Balog'atdan namoz boshlashgacha o'tgan to'liq yillar soni (Card'da ko'rsatish uchun) */
    val qazoPeriodYears: Int
        get() {
            val start = baloghatDate ?: return 0
            val end = startPrayingDate ?: return 0
            return ChronoUnit.YEARS.between(start, end).toInt().coerceAtLeast(0)
        }

    /** Balog'atdan namoz boshlashgacha o'tgan aniq kunlar soni — CalculateQazoUseCase uchun manba */
    val qazoPeriodDays: Long
        get() {
            val start = baloghatDate ?: return 0L
            val end = startPrayingDate ?: return 0L
            return ChronoUnit.DAYS.between(start, end).coerceAtLeast(0L)
        }

    val isStep2Complete: Boolean
        get() = name.isNotBlank() &&
                birthDate != null &&
                baloghatDate != null &&
                startPrayingDate != null
}