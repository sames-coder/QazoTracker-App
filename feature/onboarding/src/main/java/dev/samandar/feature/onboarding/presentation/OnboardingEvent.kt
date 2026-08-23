package dev.samandar.feature.onboarding.presentation

import java.time.LocalDate

sealed interface OnboardingEvent {

    // ── STEP 2: INPUT EVENTS ─────────────────────────────────────────────────
    data class NameChanged(val name: String) : OnboardingEvent
    data class GenderSelected(val isMale: Boolean) : OnboardingEvent
    data class BirthDateChanged(val date: LocalDate) : OnboardingEvent
    data class BaloghatDateChanged(val date: LocalDate) : OnboardingEvent
    data class StartPrayingDateChanged(val date: LocalDate) : OnboardingEvent
    data class DailyTargetChanged(val target: Int) : OnboardingEvent

    // ── NAVIGATION EVENTS ────────────────────────────────────────────────────
    data object NextStepClicked : OnboardingEvent
    data object PreviousStepClicked : OnboardingEvent

    // ── FINAL ACTION ─────────────────────────────────────────────────────────
    data object CompleteOnboarding : OnboardingEvent
}