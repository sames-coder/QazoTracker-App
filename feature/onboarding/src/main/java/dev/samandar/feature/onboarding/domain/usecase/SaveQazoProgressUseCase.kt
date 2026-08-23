package dev.samandar.feature.onboarding.domain.usecase

import dev.samandar.core.database.dao.QazoDao
import dev.samandar.core.database.toEntity
import dev.samandar.core.model.QazoProgress
import javax.inject.Inject

/**
 * Hisoblangan qazo ro'yxatini ma'lumotlar bazasiga saqlaydi.
 *
 * Bu UseCase faqat onboarding tugaganda bir marta chaqiriladi.
 * [QazoDao.insertQazoList] → REPLACE strategiyasi ishlatadi,
 * shuning uchun mavjud ma'lumotlar ustiga yoziladi (idempotent).
 *
 * @param qazoDao Room DAO — Hilt orqali inject qilinadi
 */
class SaveQazoProgressUseCase @Inject constructor(
    private val qazoDao: QazoDao
) {
    /**
     * @param qazoList [CalculateQazoUseCase.execute] dan qaytgan natija
     */
    suspend fun execute(qazoList: List<QazoProgress>) {
        require(qazoList.isNotEmpty()) { "Saqlash uchun qazo ro'yxati bo'sh bo'lmasligi kerak" }

        val entities = qazoList.map { it.toEntity() }
        qazoDao.insertQazoList(entities)
    }
}