package dev.samandar.calendar.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.calendar.domain.model.CalendarDay
import dev.samandar.calendar.domain.model.CalendarYearSummary
import dev.samandar.calendar.domain.repository.CalendarRepository
import dev.samandar.calendar.presentation.CalendarIntent
import dev.samandar.calendar.presentation.CalendarUiState
import dev.samandar.calendar.presentation.DayDetailUiState
import dev.samandar.calendar.presentation.MarkResult
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.entity.QazoDayStatus
import dev.samandar.core.database.repository.QazoRepository
import dev.samandar.core.model.NamozType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

/** DataStore'dan bitta coherent snapshot sifatida olinadigan kalendar sozlamalari. */
private data class CalendarPreferences(
    val baloghatDate: LocalDate,
    val startPrayingDate: LocalDate,
    val lastViewedYear: Int?,
) {
    private val minYear: Int
        get() = baloghatDate.year

    private val maxYear: Int
        get() = maxOf(minYear, LocalDate.now().year + 1)

    fun initialYear(): Int = normalizeYear(lastViewedYear ?: minYear)

    fun normalizeYear(year: Int): Int = year.coerceIn(minYear, maxYear)
}

/** Room oqimini yaratish uchun o'zgarmas, compare qilinadigan input. */
private data class CalendarRequest(
    val selectedYear: Int,
    val baloghatDate: LocalDate,
    val startPrayingDate: LocalDate,
)

/**
 * Kalendar faqat tanlangan yilni Room'dan olib keladi. Initial yil avval
 * DataStore'dan to'liq bootstrap qilinadi; shu sabab ekran default yilni bir
 * frame ko'rsatib, keyin saqlangan yilga sakramaydi.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: CalendarRepository,
    private val qazoRepository: QazoRepository,
    private val userPreferences: UserPreferences,
) : ViewModel() {

    private val calendarPreferences: StateFlow<CalendarPreferences?> = combine(
        userPreferences.baloghatDate,
        userPreferences.startPrayingDate,
        userPreferences.lastViewedYearOrNull,
    ) { baloghatDate, startPrayingDate, lastViewedYear ->
        CalendarPreferences(
            baloghatDate = baloghatDate,
            startPrayingDate = startPrayingDate,
            lastViewedYear = lastViewedYear,
        )
    }.distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null,
        )

    /** Null bo'lsa bootstrap tugamagan; bu holatda Room so'rovi boshlanmaydi. */
    private val selectedYear = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<CalendarUiState> = combine(
        calendarPreferences.filterNotNull(),
        selectedYear.filterNotNull(),
    ) { preferences, year ->
        CalendarRequest(
            selectedYear = preferences.normalizeYear(year),
            baloghatDate = preferences.baloghatDate,
            startPrayingDate = preferences.startPrayingDate,
        )
    }.distinctUntilChanged()
        .flatMapLatest { request ->
            repository.getCalendarDays(request.selectedYear)
                .map { dbDays -> createReadyUiState(request, dbDays) }
                .onStart {
                    emit(
                        CalendarUiState(
                            isReady = false,
                            selectedYear = request.selectedYear,
                            minYear = request.baloghatDate.year,
                            startPrayingYear = request.startPrayingDate.year,
                        )
                    )
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = CalendarUiState(),
        )

    /** Tanlangan kun uchun detail sheet holati. */
    private val _dayDetail = MutableStateFlow<DayDetailUiState>(DayDetailUiState.Idle)
    val dayDetail: StateFlow<DayDetailUiState> = _dayDetail.asStateFlow()

    /** Foydalanuvchiga ko'rsatiladigan bir martalik natija. */
    private val _event = MutableSharedFlow<MarkResult>(extraBufferCapacity = 1)
    val event: SharedFlow<MarkResult> = _event.asSharedFlow()

    init {
        viewModelScope.launch {
            calendarPreferences.filterNotNull().collect { preferences ->
                selectedYear.update { currentYear ->
                    when (currentYear) {
                        null -> preferences.initialYear()
                        else -> preferences.normalizeYear(currentYear)
                    }
                }
            }
        }
    }

    fun onIntent(intent: CalendarIntent) {
        when (intent) {
            is CalendarIntent.ChangeYear -> changeYear(intent.year)
            is CalendarIntent.SelectDate -> loadDayDetail(intent.date)
            is CalendarIntent.MarkAsDone -> markPrayer(intent.type, intent.targetDate)
            CalendarIntent.DismissDetail -> _dayDetail.value = DayDetailUiState.Idle
        }
    }

    private fun changeYear(year: Int) {
        val preferences = calendarPreferences.value ?: return
        val normalizedYear = preferences.normalizeYear(year)
        if (selectedYear.value == normalizedYear) return

        selectedYear.value = normalizedYear
        viewModelScope.launch { userPreferences.saveLastViewedYear(normalizedYear) }
    }

    /**
     * Day detail ochilganda har bir namoz turi uchun gap-free holatini
     * parallel tekshiradi. Room/DataStore suspending API'lari UI threadni
     * bloklamaydi.
     */
    private fun loadDayDetail(date: LocalDate) {
        _dayDetail.value = DayDetailUiState.Loading

        viewModelScope.launch {
            val dateString = date.format(DATE_FORMATTER)
            val entity = repository.getDayDetails(dateString)

            val markableTypes = coroutineScope {
                NamozType.entries
                    .map { type -> type to async { qazoRepository.canMarkPrayer(type, dateString) } }
                    .associate { (type, canMark) -> type to canMark.await() }
                    .filterValues { it }
                    .keys
            }

            _dayDetail.value = DayDetailUiState.Ready(
                date = date,
                entity = entity,
                markableTypes = markableTypes,
            )
        }
    }

    /** GAP-free FIFO qoidasi bilan yagona yozish nuqtasi. */
    private fun markPrayer(type: NamozType, targetDate: LocalDate) {
        val current = _dayDetail.value as? DayDetailUiState.Ready ?: return
        if (current.pendingType != null || type !in current.markableTypes) return

        _dayDetail.value = current.copy(pendingType = type)

        viewModelScope.launch {
            val dateString = targetDate.format(DATE_FORMATTER)

            if (qazoRepository.canMarkPrayer(type, dateString)) {
                qazoRepository.markQazoDoneForDate(type, dateString)
                loadDayDetail(targetDate)
                _event.emit(MarkResult.Success(type))
            } else {
                val earliestGap = qazoRepository.findEarliestUnreadDate(type)
                _dayDetail.value = current.copy(pendingType = null)
                _event.emit(MarkResult.GapError(type, earliestGap))
            }
        }
    }

    /**
     * 12 oy uchun grid va annual summary bir marta, Default dispatcherda
     * quriladi. Compose faqat tayyor immutable state'ni o'qiydi.
     */
    private suspend fun createReadyUiState(
        request: CalendarRequest,
        dbDays: List<CalendarDay>,
    ): CalendarUiState = withContext(Dispatchers.Default) {
        val today = LocalDate.now()
        val databaseDays = dbDays.associateBy(CalendarDay::date)
        val groupedDays = buildGroupedDays(
            year = request.selectedYear,
            databaseDays = databaseDays,
            baloghatDate = request.baloghatDate,
            startPrayingDate = request.startPrayingDate,
            today = today,
        )

        CalendarUiState(
            isReady = true,
            selectedYear = request.selectedYear,
            minYear = request.baloghatDate.year,
            startPrayingYear = request.startPrayingDate.year,
            groupedDays = groupedDays,
            annualSummary = CalendarYearSummary.from(groupedDays.values.flatten(), today),
        )
    }

    private fun buildGroupedDays(
        year: Int,
        databaseDays: Map<LocalDate, CalendarDay>,
        baloghatDate: LocalDate,
        startPrayingDate: LocalDate,
        today: LocalDate,
    ): Map<Int, List<CalendarDay>> = buildMap(capacity = 12) {
        for (month in 1..12) {
            put(
                month,
                buildMonth(
                    year = year,
                    month = month,
                    databaseDays = databaseDays,
                    baloghatDate = baloghatDate,
                    startPrayingDate = startPrayingDate,
                    today = today,
                ),
            )
        }
    }

    private fun buildMonth(
        year: Int,
        month: Int,
        databaseDays: Map<LocalDate, CalendarDay>,
        baloghatDate: LocalDate,
        startPrayingDate: LocalDate,
        today: LocalDate,
    ): List<CalendarDay> {
        val firstDay = LocalDate.of(year, month, 1)
        val startOffset = firstDay.dayOfWeek.value - 1

        val padding = List(startOffset) { index ->
            CalendarDay(
                date = firstDay.minusDays((startOffset - index).toLong()),
                status = QazoDayStatus.NOT_APPLICABLE,
                isPadding = true,
            )
        }

        val days = List(firstDay.lengthOfMonth()) { index ->
            val date = firstDay.plusDays(index.toLong())
            when {
                date.isBefore(baloghatDate) -> CalendarDay(
                    date = date,
                    status = QazoDayStatus.NOT_APPLICABLE,
                )

                else -> databaseDays[date]?.copy(isPadding = false) ?: CalendarDay(
                    date = date,
                    status = determineStatus(
                        date = date,
                        startPrayingDate = startPrayingDate,
                        today = today,
                    ),
                )
            }
        }

        return padding + days
    }

    /**
     * DB'da yozuv bo'lmagan kunlar uchun fallback. `startPrayingDate` bilan
     * kun darajasida solishtirish qazo va ado davrlarini aniq ajratadi.
     */
    private fun determineStatus(
        date: LocalDate,
        startPrayingDate: LocalDate,
        today: LocalDate,
    ): QazoDayStatus = when {
        !date.isBefore(today) -> QazoDayStatus.NOT_READ
        date.isBefore(startPrayingDate) -> QazoDayStatus.NOT_READ
        else -> QazoDayStatus.FULLY_READ
    }
}
