package dev.samandar.core.model.onBoarding


data class OnBoardingData(
    val name: String,
    val age: Int,
    val pubertyAge: Int,                  // Balog'at yoshi
    val startedYearNamoz: Int? = null,    // Namozni boshlagan yili (ixtiyoriy)
    val numberYearsNotRead: Int? = null   // O'qilmagan yillar soni (ixtiyoriy)
)