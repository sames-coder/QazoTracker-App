package dev.samandar.education.domain.usecase

import dev.samandar.education.domain.model.Article
import dev.samandar.education.domain.repository.EducationRepository
import javax.inject.Inject


/**
 * UseCase — bitta aniq biznes amalni ifodalaydi ("maqolalarni olish").
 * Hozircha bu Repository'ni faqat chaqirayotganday ko'rinishi mumkin,
 * lekin real loyihada bu yerga qo'shimcha logika qo'shiladi:
 * masalan, keshni tekshirish, saralash, filtrlash va h.k.
 *
 * `operator fun invoke` — bu UseCase'ni funksiya kabi chaqirish imkonini beradi:
 * getArticlesUseCase() — bu getArticlesUseCase.invoke() bilan bir xil, lekin qisqaroq.
 */


class GetArticlesUseCase @Inject constructor(
    private val repository: EducationRepository
){
    suspend operator fun invoke() : Result<List<Article>>{
        return repository.getArticles()
    }
}