package dev.samandar.statistics.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.statistics.domain.model.MonthlyQazoStats
import dev.samandar.statistics.domain.model.NamozTypeStat
import dev.samandar.statistics.domain.model.StreakStats
import dev.samandar.statistics.domain.model.WeeklyStats
import dev.samandar.statistics.domain.repository.StatisticsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class WeeklyStatsUiState(
    val weeklyStats: WeeklyStats? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val weekOffset: Int = 0,
    val canGoForward: Boolean = false,
)

data class MonthlyQazoUiState(
    val monthlyStats: MonthlyQazoStats? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val monthOffset: Int = 0,
    val canGoForward: Boolean = false,
    val canGoBack: Boolean = true,
    // ✅ Endi "eng qadimgi oy"da emas, "hozir ustida ishlanayotgan oy"da
    // turibmizmi — shuni bildiradi. Markaziy tugma shu holatga qaytaradi.
    val isAtFocusMonth: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val statisticsRepository: StatisticsRepository,
) : ViewModel() {

    private val _weekOffset = MutableStateFlow(0)
    private val _uiState = MutableStateFlow(WeeklyStatsUiState())
    val uiState: StateFlow<WeeklyStatsUiState> = _uiState.asStateFlow()

    private val _monthOffset = MutableStateFlow(0)
    // ✅ Foydalanuvchi qo'lda navigatsiya qilganda false bo'ladi — shunda
    // focus oy o'zgarsa ham, hozir ko'rib turgan oyi "tepasidan olib
    // qo'yilmaydi". Markaziy tugma bosilsa, qayta true bo'ladi.
    private val _isFollowingFocus = MutableStateFlow(true)
    private val _monthlyUiState = MutableStateFlow(MonthlyQazoUiState())
    val monthlyUiState: StateFlow<MonthlyQazoUiState> = _monthlyUiState.asStateFlow()

    val namozTypeStats: StateFlow<List<NamozTypeStat>> =
        statisticsRepository.observeNamozTypeStats()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streakStats: StateFlow<StreakStats> =
        statisticsRepository.observeStreakStats()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StreakStats())


    val estimatedFinishDate: StateFlow<String> =
        statisticsRepository.observeEstimatedFinishDate()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "—")

    @Volatile private var earliestMonthOffset: Int? = null

    init {
        _weekOffset
            .flatMapLatest { offset ->
                _uiState.update { it.copy(isLoading = true, errorMessage = null, weekOffset = offset) }
                statisticsRepository.observeWeeklyStats(weekOffset = offset)
            }
            .onEach { stats ->
                _uiState.update {
                    it.copy(weeklyStats = stats, isLoading = false, errorMessage = null, canGoForward = _weekOffset.value < 0)
                }
            }
            .catch { t -> _uiState.update { it.copy(isLoading = false, errorMessage = t.message ?: "Noma'lum xatolik yuz berdi") } }
            .launchIn(viewModelScope)

        combine(
            _monthOffset,
            statisticsRepository.observeTrackingStartDate(),
            statisticsRepository.observeFocusMonthOffset(),
            _isFollowingFocus,
        ) { offset, trackingStart, focusOffset, following ->
            FourTuple(offset, trackingStart, focusOffset, following)
        }
            .flatMapLatest { (offset, trackingStart, focusOffset, following) ->
                val trackingMonth = YearMonth.from(trackingStart)
                val currentMonth = YearMonth.now()
                val earliestOffset = -ChronoUnit.MONTHS.between(trackingMonth, currentMonth).toInt()
                earliestMonthOffset = earliestOffset

                // ✅ ASOSIY MANTIQ: "kuzatish" rejimida bo'lsak (default —
                // birinchi ochilishda ham shunday), offset har doim
                // focusOffset'ga tenglashtiriladi. Foydalanuvchi qazo
                // belgilab, oy tugasa — focusOffset o'zgaradi, va bu yerda
                // avtomatik keyingi oyga sirg'anib o'tadi.
                val targetOffset = if (following) focusOffset.coerceIn(earliestOffset, 0) else offset
                if (targetOffset != offset) {
                    _monthOffset.value = targetOffset
                    return@flatMapLatest emptyFlow()
                }

                _monthlyUiState.update { it.copy(isLoading = true, errorMessage = null, monthOffset = offset) }
                statisticsRepository.observeMonthlyStats(monthOffset = offset)
                    .map { stats -> QuadResult(stats, earliestOffset, offset, focusOffset) }
            }
            .onEach { result ->
                _monthlyUiState.update {
                    it.copy(
                        monthlyStats = result.stats,
                        isLoading = false,
                        errorMessage = null,
                        canGoForward = result.offset < 0,
                        canGoBack = result.offset > result.earliestOffset,
                        isAtFocusMonth = result.offset == result.focusOffset,
                    )
                }
            }
            .catch { t -> _monthlyUiState.update { it.copy(isLoading = false, errorMessage = t.message ?: "Noma'lum xatolik yuz berdi") } }
            .launchIn(viewModelScope)
    }

    fun goToPreviousWeek() { _weekOffset.update { it - 1 } }
    fun goToNextWeek() { if (_weekOffset.value < 0) _weekOffset.update { it + 1 } }
    fun goToCurrentWeek() { _weekOffset.value = 0 }
    fun retryWeekly() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        _weekOffset.update { it }
    }

    fun goToPreviousMonth() {
        _isFollowingFocus.value = false
        val earliest = earliestMonthOffset
        if (earliest == null || _monthOffset.value > earliest) {
            _monthOffset.update { it - 1 }
        }
    }

    fun goToNextMonth() {
        _isFollowingFocus.value = false
        if (_monthOffset.value < 0) _monthOffset.update { it + 1 }
    }

    /** ✅ Markaziy tugma — "hozir ustida ishlanayotgan oy"ga qaytaradi va avto-kuzatishni tiklaydi. */
    fun goToFocusMonth() {
        _isFollowingFocus.value = true
    }

    fun retryMonthly() {
        _monthlyUiState.update { it.copy(isLoading = true, errorMessage = null) }
        _monthOffset.update { it }
    }

    private data class FourTuple(val offset: Int, val trackingStart: java.time.LocalDate, val focusOffset: Int, val following: Boolean)
    private data class QuadResult(val stats: MonthlyQazoStats, val earliestOffset: Int, val offset: Int, val focusOffset: Int)
}