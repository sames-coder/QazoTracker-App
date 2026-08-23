package dev.samandar.education.presentation.mvi


/**
 * Foydalanuvchi UI orqali bajarishi mumkin bo'lgan barcha harakatlar.
 * Sealed interface ishlatiladi (sealed class emas), chunki bu Intent'lar
 * hech qanday umumiy holatga ega emas, faqat "turlarni" ifodalaydi —
 * bu Kotlin'ning zamonaviy tavsiyasi (kamroq boilerplate).
 */


sealed interface EducationIntent {
    data object LoadArticles : EducationIntent
    data object Retry : EducationIntent
    data class ArticleClicked(val articleId: String) : EducationIntent
}