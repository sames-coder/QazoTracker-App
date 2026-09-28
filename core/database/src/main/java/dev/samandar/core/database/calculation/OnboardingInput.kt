package dev.samandar.core.database.calculation

import java.time.LocalDate

/**
 * Qazo hisoblash uchun zarur bo'lgan barcha xom ma'lumotlar.
 *
 * ⚠️ MUHIM (modul arxitekturasi): bu klass ataylab `core:database` modulida turadi,
 * `feature:onboarding`da emas. Sabab — [QazoCalculator]ni ham `feature:onboarding`
 * (onboarding oqimida), ham `core:database`dagi `QazoRepository` (fallback seeding)
 * ishlatadi. `core:database` hech qachon `feature:onboarding`ga bog'liq bo'lmasligi
 * kerak (pastki qatlam yuqori qatlamni bilmaydi) — aks holda circular dependency
 * hosil bo'ladi:  feature:onboarding → core:database → feature:onboarding.
 */
data class OnboardingInput(
    val name: String,
    val isMale: Boolean,

    val birthDate: LocalDate,
    val baloghatDate: LocalDate,
    val startPrayingDate: LocalDate,

    /** Namozni boshlagandan keyingi uzilish davri, kunlarda */
    val interruptionDays: Long = 0L,

    /** Ilovadan oldin allaqachon o'qib bo'lingan qazolar soni, kunlarda */
    val preAppQazoDays: Int = 0,

    /**
     * Faqat ayollar uchun: qazo davrining ichiga to'g'ri kelgan hayz/nifosning
     * jami kunlari. Bu kunlarda namoz farz bo'lmagani uchun qazo qarzi yo'q.
     *
     * Qiymat foydalanuvchining hisob-kitobi yoki ishonchli taxmini bo'lishi kerak;
     * uni "oylik o'rtacha" yoki farzandlar sonidan avtomatik chiqarib bo'lmaydi.
     */
    val excusedPrayerDays: Int = 0,

    val dailyTarget: Int,
)
