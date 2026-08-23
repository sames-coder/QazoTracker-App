package dev.samandar.feature.onboarding.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.dao.QazoDao
import dev.samandar.feature.onboarding.domain.usecase.CalculateQazoUseCase
import dev.samandar.feature.onboarding.domain.usecase.SaveQazoProgressUseCase
import dev.samandar.feature.onboarding.domain.usecase.SaveUserProfileUseCase
import javax.inject.Singleton

/**
 * Onboarding feature moduli uchun Hilt DI.
 *
 * Eslatma: [CalculateQazoUseCase], [SaveQazoProgressUseCase], [SaveUserProfileUseCase]
 * barchasida @Inject constructor() bor — shuning uchun ular Hilt tomonidan
 * avtomatik yaratiladi. Bu modul faqat ularni explicitly provide qilishni
 * ko'rsatish maqsadida yozilgan (ixtiyoriy, lekin loyiha tuzilishi uchun foydali).
 *
 * Agar @Inject constructor() bilan ishlasangiz, bu modulni o'chirib tashlasangiz ham bo'ladi.
 */
@Module
@InstallIn(SingletonComponent::class)
object OnboardingModule {

    @Provides
    @Singleton
    fun provideCalculateQazoUseCase(): CalculateQazoUseCase =
        CalculateQazoUseCase()

    @Provides
    @Singleton
    fun provideSaveQazoProgressUseCase(
        qazoDao: QazoDao
    ): SaveQazoProgressUseCase =
        SaveQazoProgressUseCase(qazoDao)

    @Provides
    @Singleton
    fun provideSaveUserProfileUseCase(
        userPreferences: UserPreferences
    ): SaveUserProfileUseCase =
        SaveUserProfileUseCase(userPreferences)
}