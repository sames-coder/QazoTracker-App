package dev.samandar.education.domain.repository

import dev.samandar.education.domain.model.Article

/**
 * Domain qatlami FAQAT shu interfeysni biladi, uning ortida Retrofit
 * turganidan bexabar. Bu Dependency Inversion Principle'ning aynan o'zi:
 * yuqori darajadagi modul (domain) quyi darajadagi modul (data)ga emas,
 * balki ikkalasi ham abstraktsiyaga (shu interfeys) bog'liq.
 */
interface EducationRepository {
    suspend fun getArticles(): Result<List<Article>>
}