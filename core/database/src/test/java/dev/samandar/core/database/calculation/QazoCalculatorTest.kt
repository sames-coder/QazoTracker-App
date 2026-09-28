package dev.samandar.core.database.calculation

import dev.samandar.core.model.NamozType
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class QazoCalculatorTest {

    private val calculator = QazoCalculator()

    @Test
    fun `woman excused days are deducted from every prayer type`() {
        val result = calculator.calculate(input(isMale = false, excusedPrayerDays = 10))

        assertEquals(NamozType.entries.toSet(), result.map { it.namozType }.toSet())
        assertEquals(List(NamozType.entries.size) { 90 }, result.map { it.totalNeeded })
    }

    @Test
    fun `male input ignores women-specific excused days`() {
        val result = calculator.calculate(input(isMale = true, excusedPrayerDays = 10))

        assertEquals(List(NamozType.entries.size) { 100 }, result.map { it.totalNeeded })
    }

    @Test
    fun `completed full qazo days cannot make debt negative`() {
        val result = calculator.calculate(input(preAppQazoDays = 500))

        assertEquals(List(NamozType.entries.size) { 0 }, result.map { it.totalNeeded })
    }

    @Test
    fun `daily target is retained for every saved prayer row`() {
        val result = calculator.calculate(input())

        assertEquals(List(NamozType.entries.size) { 1 }, result.map { it.dailyTarget })
    }

    private fun input(
        isMale: Boolean = false,
        excusedPrayerDays: Int = 0,
        preAppQazoDays: Int = 0,
    ) = OnboardingInput(
        name = "Test",
        isMale = isMale,
        birthDate = LocalDate.of(1990, 1, 1),
        baloghatDate = LocalDate.of(2000, 1, 1),
        startPrayingDate = LocalDate.of(2000, 4, 10),
        excusedPrayerDays = excusedPrayerDays,
        preAppQazoDays = preAppQazoDays,
        dailyTarget = 1,
    )
}
