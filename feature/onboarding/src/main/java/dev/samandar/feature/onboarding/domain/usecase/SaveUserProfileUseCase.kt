package dev.samandar.feature.onboarding.domain.usecase

import dev.samandar.core.database.UserPreferences
import javax.inject.Inject

/**
 * Foydalanuvchi profilini (ism va jins) DataStore-ga saqlaydi.
 *
 * Nima uchun DataStore, DB emas?
 *  — Ism va jins kichik, tez-tez o'qiladigan ma'lumot.
 *    Room overkill bo'ladi; DataStore preferences bunga to'liq mos.
 *
 * Nima uchun alohida UseCase?
 *  — Kelajakda backend sync yoki profil tahrirlash qo'shilsa,
 *    faqat shu UseCase o'zgaradi — ViewModel tegilmaydi.
 *
 * @param userPreferences DataStore wrapper — Hilt orqali inject qilinadi
 */
class SaveUserProfileUseCase @Inject constructor(
    private val userPreferences: UserPreferences
) {
    suspend fun execute(name: String, isMale: Boolean, dailyTarget: Int) {
        require(name.isNotBlank()) { "Ism bo'sh bo'lmasligi kerak" }

        // 🔥 dailyTarget ham profil ma'lumotlari bilan birga DataStore-ga saqlanadi
        userPreferences.saveUserProfile(
            name = name.trim(),
            isMale = isMale,
            dailyTarget = dailyTarget
        )
    }
}