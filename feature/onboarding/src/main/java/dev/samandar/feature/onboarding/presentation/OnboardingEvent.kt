package dev.samandar.feature.onboarding.presentation

import java.time.LocalDate

sealed interface OnboardingEvent {

    // ── STEP 2 ───────────────────────────────────────────────────────────────
    data class NameChanged(val name: String) : OnboardingEvent
    data class GenderSelected(val isMale: Boolean) : OnboardingEvent
    data class BirthDateChanged(val date: LocalDate) : OnboardingEvent
    data class BaloghatDateChanged(val date: LocalDate) : OnboardingEvent
    data class StartPrayingDateChanged(val date: LocalDate) : OnboardingEvent

    // ── STEP 3: Uzilish va oldingi qazolar ─────────────────────────────────
    data class InterruptionToggled(val hasInterruption: Boolean) : OnboardingEvent
    data class InterruptionPeriodChanged(val years: Int, val months: Int) : OnboardingEvent
    data class PreAppQazoDaysChanged(val days: Int) : OnboardingEvent

    // ── STEP 3: Faqat ayollar uchun ─────────────────────────────────────────
    data class ExcusedPrayerDaysChanged(val days: Int) : OnboardingEvent

    // ── STEP 3: Kunlik maqsad ───────────────────────────────────────────────
    data class DailyTargetChanged(val target: Int) : OnboardingEvent

    // ── NAVIGATION ───────────────────────────────────────────────────────────
    data object NextStepClicked : OnboardingEvent
    data object PreviousStepClicked : OnboardingEvent
    data object CompleteOnboarding : OnboardingEvent
}
