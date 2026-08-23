package dev.samandar.calendar.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.calendar.domain.model.CalendarDay
import dev.samandar.calendar.domain.repository.CalendarRepository
import dev.samandar.calendar.presentation.CalendarIntent
import dev.samandar.calendar.presentation.CalendarUiState
import dev.samandar.calendar.presentation.DayDetailUiState
import dev.samandar.calendar.presentation.MarkResult
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.entity.QazoDayStatus
import dev.samandar.core.database.repository.QazoRepository
import dev.samandar.core.model.NamozType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

private val DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd")

/**
 * ─────────────────────────────────────────────────────────────────────────
 * SANALAR MODELI (3 DAVR):
 *
 * 🔴 1-DAVR — HAQIQIY QAZO:      baloghatDate <= date < startPrayingDate
 * 🟢 2-DAVR — O'Z VAQTIDA ADO:   startPrayingDate <= date < today
 * ⚪️ 3-DAVR — BUGUN / KELAJAK:   date >= today
 *
 * `minYear`      → chips balog'at yilidan boshlanadi (qazo yillari ko'rinsin)
 * `startPrayingYear` → chips ichida 🔴/🟢 badge chegarasini aniqlaydi
 * status hisoblash → kun darajasida (LocalDate solishtirish), yil emas
 * ─────────────────────────────────────────────────────────────────────────
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: CalendarRepository,
    private val qazoRepository: QazoRepository,
    private val userPreferences: UserPreferences,
) : ViewModel() {

    // ── Ichki holat ─────────────────────────────────────────────────────────

    private val _selectedYear = MutableStateFlow<Int?>(null) // null = hali init bo'lmagan

    // ── Tashqi UI holatlari ─────────────────────────────────────────────────

    /**
     * Asosiy UI state: reaktiv kombinatsiya.
     *
     * ✅ TO'G'RILANDI: `minYear` endi `baloghatDate.year` asosida — kalendar
     * chips balog'at yilidan boshlanadi (shunda 🔴 haqiqiy qazo yillari ham
     * ko'rinadi). Status chegarasi uchun to'liq `startPrayingDate` (LocalDate)
     * uzatiladi — kun darajasida aniq bo'linish uchun (faqat yil emas).
     */
    val uiState: StateFlow<CalendarUiState> = combine(
        userPreferences.baloghatDate,
        userPreferences.startPrayingDate,
        _selectedYear,
    ) { baloghatDate, startPrayingDate, selectedYear ->
        Triple(baloghatDate, startPrayingDate, selectedYear ?: baloghatDate.year)
    }.flatMapLatest { (baloghatDate, startPrayingDate, year) ->
        repository.getCalendarDays(year.toString()).map { dbDays ->
            val dbMap   = dbDays.associateBy { it.date }
            val today   = LocalDate.now()
            val grouped = buildGroupedDays(year, dbMap, baloghatDate, startPrayingDate, today)
            CalendarUiState(
                selectedYear     = year,
                minYear          = baloghatDate.year,
                startPrayingYear = startPrayingDate.year,
                groupedDays      = grouped,
            )
        }
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState(),
    )

    /** Tanlangan kun uchun detail sheet holati */
    private val _dayDetail = MutableStateFlow<DayDetailUiState>(DayDetailUiState.Idle)
    val dayDetail: StateFlow<DayDetailUiState> = _dayDetail.asStateFlow()

    /** Foydalanuvchiga xabar (snackbar) */
    private val _event = MutableSharedFlow<MarkResult>(extraBufferCapacity = 1)
    val event: SharedFlow<MarkResult> = _event.asSharedFlow()

    // ── Ilk boshlash ────────────────────────────────────────────────────────

    init {
        /**
         * ✅ TO'G'RILANDI: default screen state.
         *
         * - Agar foydalanuvchi ilgari kalendarni ko'rgan bo'lsa (`lastViewedYearOrNull`
         *   saqlangan) → o'sha yil ochiladi.
         * - Aks holda (birinchi marta ochilyapti) → ENG BIRINCHI QAZO YILI
         *   (balog'at yili) avtomatik tanlanadi — chunki foydalanuvchi taqvimga
         *   aynan qazosini belgilash uchun kiradi, joriy yil emas.
         */
        viewModelScope.launch {
            val savedYear    = userPreferences.lastViewedYearOrNull.firstOrNull()
            val baloghatYear = userPreferences.baloghatDate.firstOrNull()?.year
            _selectedYear.value = savedYear ?: baloghatYear ?: LocalDate.now().year
        }
    }

    // ── Intent handler ──────────────────────────────────────────────────────

    fun onIntent(intent: CalendarIntent) {
        when (intent) {
            is CalendarIntent.ChangeYear    -> changeYear(intent.year)
            is CalendarIntent.SelectDate    -> loadDayDetail(intent.date)
            is CalendarIntent.MarkAsDone    -> markPrayer(intent.type, intent.targetDate)
            is CalendarIntent.DismissDetail -> _dayDetail.value = DayDetailUiState.Idle
        }
    }

    // ── Private amallar ─────────────────────────────────────────────────────

    private fun changeYear(year: Int) {
        _selectedYear.value = year
        viewModelScope.launch { userPreferences.saveLastViewedYear(year) }
    }

    /**
     * Kun tafsilotini yuklaydi VA har bir namoz turi uchun
     * "gapsiz belgilash mumkinmi" holatini oldindan hisoblaydi.
     */
    private fun loadDayDetail(date: LocalDate) {
        _dayDetail.value = DayDetailUiState.Loading
        viewModelScope.launch {
            val dateStr = date.format(DATE_FMT)
            val entity  = repository.getDayDetails(dateStr)

            val markable = coroutineScope {
                NamozType.entries
                    .map { type -> type to async { qazoRepository.canMarkPrayer(type, dateStr) } }
                    .associate { (type, deferred) -> type to deferred.await() }
                    .filterValues { it }
                    .keys
            }

            _dayDetail.value = DayDetailUiState.Ready(
                date          = date,
                entity        = entity,
                markableTypes = markable,
            )
        }
    }

    /**
     * GAP-FREE FIFO + YAGONA yozish nuqtasi.
     */
    private fun markPrayer(type: NamozType, targetDate: LocalDate) {
        val current = _dayDetail.value as? DayDetailUiState.Ready ?: return

        if (current.pendingType != null) return
        if (type !in current.markableTypes) return

        _dayDetail.value = current.copy(pendingType = type)

        viewModelScope.launch {
            val dateStr = targetDate.format(DATE_FMT)

            if (qazoRepository.canMarkPrayer(type, dateStr)) {
                qazoRepository.markQazoDoneForDate(type, dateStr)
                loadDayDetail(targetDate)
                _event.emit(MarkResult.Success(type))
            } else {
                val earliestGap = qazoRepository.findEarliestUnreadDate(type)
                _dayDetail.value = current.copy(pendingType = null)
                _event.emit(MarkResult.GapError(type, earliestGap))
            }
        }
    }

    // ── Yordamchi: UI uchun oy-kunlar qurilishi ────────────────────────────


    private fun buildGroupedDays(
        year: Int,
        dbMap: Map<LocalDate, CalendarDay>,
        baloghatDate: LocalDate,
        startPrayingDate: LocalDate,
        today: LocalDate,
    ): Map<Int, List<CalendarDay>> = (1..12).associateWith { month ->
        buildMonth(year, month, dbMap, baloghatDate, startPrayingDate, today)
    }

    private fun buildMonth(
        year: Int,
        month: Int,
        dbMap: Map<LocalDate, CalendarDay>,
        baloghatDate: LocalDate,
        startPrayingDate: LocalDate,
        today: LocalDate,
    ): List<CalendarDay> {
        val firstDay    = LocalDate.of(year, month, 1)
        val startOffset = (firstDay.dayOfWeek.value - 1) % 7

        val padding = List(startOffset) { i ->
            CalendarDay(
                date      = firstDay.minusDays((startOffset - i).toLong()),
                status    = QazoDayStatus.NOT_APPLICABLE,
                isPadding = true,
            )
        }

        val days = List(firstDay.lengthOfMonth()) { index ->
            val date = firstDay.plusDays(index.toLong())

            // ✅ YANGI: balog'atdan OLDINGI kunlar — DB'da umuman yo'q va
            // bo'lishi ham shart emas. Bunday kunlar uchun DB'ga qaramasdan,
            // to'g'ridan-to'g'ri NOT_APPLICABLE qaytariladi — foydalanuvchiga
            // "bu davr sizga tegishli emas" deb ko'rsatish uchun.
            if (date.isBefore(baloghatDate)) {
                CalendarDay(date = date, status = QazoDayStatus.NOT_APPLICABLE, isPadding = false)
            } else {
                dbMap[date]?.copy(isPadding = false)
                    ?: CalendarDay(
                        date      = date,
                        status    = determineStatus(date, startPrayingDate, today),
                        isPadding = false,
                    )
            }
        }

        return padding + days
    }


    /**
     * ✅ TO'G'RILANDI: 3 aniq davrga bo'linadi, `startPrayingDate` bilan
     * KUN darajasida (LocalDate) solishtiriladi — yil darajasida emas.
     *
     * 🔴 date < startPrayingDate            → HAQIQIY QAZO (balog'atdan namoz boshlanguncha)
     * 🟢 startPrayingDate <= date < today    → O'Z VAQTIDA ADO ETILGAN
     * ⚪️ date >= today                       → BUGUN / KELAJAK (checklist orqali to'ldiriladi)
     *
     * Eslatma: bu funksiya faqat DB'da yozuv topilmagan kunlar uchun fallback
     * hisoblanadi (masalan hali seed qilinmagan davr). Asosiy manba — Room'dagi
     * haqiqiy `QazoCalendarEntity` qiymatlari (bomdod/peshin/... = 0 yoki 1).
     */
    private fun determineStatus(
        date: LocalDate,
        startPrayingDate: LocalDate,
        today: LocalDate,
    ): QazoDayStatus = when {
        !date.isBefore(today)          -> QazoDayStatus.NOT_READ    // ⚪️ bugun/kelajak
        date.isBefore(startPrayingDate) -> QazoDayStatus.NOT_READ   // 🔴 haqiqiy qazo
        else                             -> QazoDayStatus.FULLY_READ // 🟢 o'z vaqtida ado etilgan
    }
}