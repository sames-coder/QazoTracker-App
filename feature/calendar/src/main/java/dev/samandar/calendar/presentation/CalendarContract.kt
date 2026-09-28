package dev.samandar.calendar.presentation

import dev.samandar.calendar.domain.model.CalendarDay
import dev.samandar.calendar.domain.model.CalendarYearSummary
import dev.samandar.core.database.entity.QazoCalendarEntity
import dev.samandar.core.model.NamozType
import java.time.LocalDate

// ─────────────────────────────────────────────────────────────────────────────
// UI STATE
// ─────────────────────────────────────────────────────────────────────────────

/**
 * @param selectedYear     Hozir ekranda ko'rsatilayotgan yil.
 * @param minYear           Yil-chips qatorining boshlanish nuqtasi —
 *                          ✅ TO'G'RILANDI: `baloghatDate.year` asosida,
 *                          chunki chipsda 🔴 haqiqiy qazo yillari ham
 *                          ko'rsatilishi kerak (namoz boshlangan yildan emas).
 * @param startPrayingYear  Namoz muntazam boshlangan yil —
 *                          🔴/🟢 badge chegarasini aniqlash uchun
 *                          (year < startPrayingYear → qazo yili).
 * @param groupedDays       Tanlangan yilning har bir oyi bo'yicha kunlar.
 */
data class CalendarUiState(
    /** Preferences va Room natijasi kelib, yil tayyor bo'lganda `true`. */
    val isReady: Boolean                         = false,
    val selectedYear: Int                        = LocalDate.now().year,
    val minYear: Int                              = LocalDate.now().year,
    val startPrayingYear: Int                     = LocalDate.now().year,
    val groupedDays: Map<Int, List<CalendarDay>>  = emptyMap(),
    /** Yillik banner uchun main threaddan tashqarida tayyorlangan statistika. */
    val annualSummary: CalendarYearSummary        = CalendarYearSummary(),
)

// Detail sheet uchun alohida state — asosiy state bilan aralashmasin
sealed interface DayDetailUiState {
    data object Idle    : DayDetailUiState
    data object Loading : DayDetailUiState

    data class Ready(
        val date: LocalDate,
        val entity: QazoCalendarEntity?,          // null = bazada yo'q (kelajak kun yoki eski gap)

        /**
         * Ushbu sanada GAPSIZ belgilash mumkin bo'lgan namoz turlari.
         * Bottom sheet shu ro'yxatdan foydalanib, mumkin bo'lmagan tugmalarni
         * oldindan qulflab qo'yadi.
         */
        val markableTypes: Set<NamozType> = emptySet(),

        /**
         * Hozir "ado qilinmoqda" jarayonidagi namoz turi.
         * Double-tap himoyasi uchun.
         */
        val pendingType: NamozType? = null,
    ) : DayDetailUiState
}

// ─────────────────────────────────────────────────────────────────────────────
// INTENTS
// ─────────────────────────────────────────────────────────────────────────────

sealed interface CalendarIntent {
    data class ChangeYear(val year: Int)                                  : CalendarIntent
    data class SelectDate(val date: LocalDate)                            : CalendarIntent
    data class MarkAsDone(val type: NamozType, val targetDate: LocalDate) : CalendarIntent
    data object DismissDetail                                             : CalendarIntent
}

// ─────────────────────────────────────────────────────────────────────────────
// EVENT (one-shot — Snackbar uchun)
// ─────────────────────────────────────────────────────────────────────────────

sealed interface MarkResult {
    /** Muvaffaqiyatli qo'shildi */
    data class Success(val type: NamozType) : MarkResult

    /**
     * Gap mavjud — foydalanuvchiga avval bo'sh kunlarni to'ldirish kerakligi aytiladi.
     */
    data class GapError(
        val type: NamozType,
        val earliestGapDate: LocalDate?,
    ) : MarkResult
}
