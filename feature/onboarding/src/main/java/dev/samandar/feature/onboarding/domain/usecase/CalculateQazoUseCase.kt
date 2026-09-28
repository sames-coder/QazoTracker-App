package dev.samandar.feature.onboarding.domain.usecase

import dev.samandar.core.database.calculation.QazoCalculator
import dev.samandar.core.model.QazoProgress
import dev.samandar.core.database.calculation.OnboardingInput
import javax.inject.Inject

/**
 * Onboarding natijasini hisoblovchi use case.
 *
 * Hisoblash mantig'i o'zi bu yerda YOZILMAYDI — u [QazoCalculator] orqali
 * `core:database` modulidan olinadi, chunki xuddi shu mantiq
 * [dev.samandar.core.database.repository.QazoRepository]dagi fallback seeding
 * tomonidan ham ishlatiladi. Bu use case faqat feature qatlami uchun qulay
 * "kirish nuqtasi" (facade) vazifasini bajaradi.
 */
class CalculateQazoUseCase @Inject constructor(
    private val qazoCalculator: QazoCalculator,
) {
    fun execute(input: OnboardingInput): List<QazoProgress> = qazoCalculator.calculate(input)
}