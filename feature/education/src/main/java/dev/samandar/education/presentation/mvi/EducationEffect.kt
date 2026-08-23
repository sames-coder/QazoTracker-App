package dev.samandar.education.presentation.mvi

/**
 * State'dan farqli, Effect BIR MARTALIK hodisalarni ifodalaydi —
 * masalan, ekran o'zgarganda qayta "eslab qolinmasligi" kerak bo'lgan narsalar:
 * navigatsiya, Toast, Snackbar. Agar buni State ichiga qo'ysak,
 * ekran qayta composed bo'lganda (masalan, screen rotation) o'sha Toast
 * yana ko'rsatilib qolishi mumkin — bu bug.
 */


sealed interface EducationEffect {
    data class NavigateToArticleDetails(val articleId: String) : EducationEffect
    data class ShowError(val message: String) : EducationEffect
}