package dev.samandar.feature.onboarding.domain.model

import java.time.LocalDate

/**
 * Domain qatlami uchun toza ma'lumot modeli.
 * ViewModel validatsiyadan o'tkazgandan keyin shu modelga o'giradi.
 *
 * Sanalar LocalDate — yil-only String/Int emas, chunki qazo hisobi
 * kunlar aniqligida bo'lishi kerak (yil farqi bir necha yuz kunlik
 * xatoga olib kelishi mumkin edi).
 *
 * @param name             Foydalanuvchi ismi
 * @param isMale           Jins — hisoblashda balog'at yoshi va hayz korreksiyasi farqlanadi
 * @param birthDate        Tug'ilgan sana
 * @param baloghatDate     Balog'atga yetgan sana (namoz farz bo'lgan kun)
 * @param startPrayingDate Namoz o'qishni muntazam boshlagan sana
 */
data class OnboardingInput(
    val name: String,
    val isMale: Boolean,
    val birthDate: LocalDate,
    val baloghatDate: LocalDate,
    val startPrayingDate: LocalDate,
    val dailyTarget: Int,
)