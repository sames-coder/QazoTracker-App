package dev.samandar.education.presentation.mvi

import dev.samandar.education.domain.model.Article


/**
 * Ekranning HAR QANDAY vaqtdagi to'liq holatini ifodalaydi.
 * MVI'da State bitta immutable data class bo'ladi (Compose'dagi kabi
 * har biri alohida sealed class emas) — chunki ekranda bir vaqtning o'zida
 * bir nechta narsa bo'lishi mumkin: masalan, "loading" bo'lsa ham,
 * eski ma'lumot hali ekranda turishi kerak (pull-to-refresh holati kabi).
 */



data class EducationState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null
) {
    val isEmpty: Boolean get() = articles.isEmpty() && !isLoading && error == null
}