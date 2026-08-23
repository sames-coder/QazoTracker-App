package dev.samandar.feature.dashboard.presentation

import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.entity.QazoEntity
import dev.samandar.core.database.entity.StreakEntity
import dev.samandar.core.database.repository.QazoRepository
import dev.samandar.core.model.NamozType
import dev.samandar.core.model.UzbekRegion
import dev.samandar.feature.dashboard.R
import dev.samandar.feature.dashboard.domain.usecase.CountdownState
import dev.samandar.feature.dashboard.domain.usecase.GetCountdownUseCase
import dev.samandar.feature.dashboard.presentation.components.PrayerTimeItem
import dev.samandar.network.dto.PrayerTimesDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// UI MODELLARI
// ─────────────────────────────────────────────────────────────────────────────

data class QazoRowState(
    val namozType: NamozType,
    val displayName: String,
    val remaining: Int,
)

data class TodayPrayerRowState(
    val namozType: NamozType,
    val displayName: String,
    val icon: Int,
    val isCompletedToday: Boolean,
    val isCurrentPrayer: Boolean = false,
)

data class DashboardUiState(
    val isLoading: Boolean = true,
    val userName: String = "Samandar",
    val streakDays: Int = 0,
    val isStreakActive: Boolean = false,

    // ── Hero Card uchun maydonlar ──
    val nextPrayerName: String = "",
    val nextPrayerCountdown: String = "--:--:--",
    val currentPrayerProgress: Float = 0f,
    val currentPrayerStart: String = "--:--",
    val nextPrayerEnd: String = "--:--",
    val hijriDateStr: String = "",
    val locationName: String = "",
    val heroPrayerTimes: List<PrayerTimeItem> = emptyList(),
    val activePrayerKey: String = "",

    val totalRemaining: Int = 0,
    val totalRead: Int = 0,
    val totalQazos: Int = 0,
    val estimatedFinishYear: String = "—",
    val todayCompleted: Int = 0,
    val dailyTarget: Int = 3,
    val qazoRows: List<QazoRowState> = emptyList(),
    val todayPrayerRows: List<TodayPrayerRowState> = emptyList(),
    val weeklyData: List<WeekDayUiState> = emptyList(),
)

data class WeekDayUiState(
    val label: String,
    val completed: Int,
    val total: Int,
    val isToday: Boolean = false,
)

// ─────────────────────────────────────────────────────────────────────────────
// VIEWMODEL IMPLEMENTATION
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repo: QazoRepository,
    private val userPreferences: UserPreferences,
    private val getCountdownUseCase: GetCountdownUseCase,
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repo.seedIfEmpty()
            repo.checkAndProcessMidnightSync()
        }
    }

    private val todayDateFlow = kotlinx.coroutines.flow.flow {
        while (true) {
            emit(LocalDate.now().format(dateFormatter))
            kotlinx.coroutines.delay(60_000)
        }
    }

    /**
     * Reaktiv UI State Oqimi.
     *
     * 🔴 CRASH SABABI (tuzatildi): `userPreferences.selectedRegion` turi
     * `Flow<UzbekRegion>` (enum obyekti), `Flow<String>` EMAS. Avvalgi kodda
     * bu flow to'g'ridan-to'g'ri combine'ga berilib, natija massivida
     * `args[6] as String` bilan cast qilinardi. UzbekRegion enum'ini String'ga
     * cast qilish mumkin emas — bu runtime'da `ClassCastException` bilan
     * ilovani qulatardi.
     *
     * ✅ Yechim: `.map { it.displayName() }` bilan combine'ga tushirishdan OLDIN
     * String'ga o'giramiz. Shunda pastda `as String` xavfsiz ishlaydi.
     */

    val uiState: StateFlow<DashboardUiState> = userPreferences.isOnboardingCompleted
        .flatMapLatest { completed ->
            if (!completed) {
                kotlinx.coroutines.flow.flowOf(DashboardUiState(isLoading = false))
            } else {
                repo.prayerTimesFlow
                    .flatMapLatest { timesDto ->
                        getCountdownUseCase.execute(timesDto).flatMapLatest { timerState ->
                            todayDateFlow.flatMapLatest { todayStr ->
                                combine(
                                    repo.observeAllQazos(),
                                    repo.observeTotalRemaining(),
                                    repo.observeStreak(),
                                    userPreferences.userName,
                                    repo.dailyTarget,
                                    repo.observeTodayCompleted(todayStr),
                                    userPreferences.selectedRegion.map { it.displayName() },
                                ) { args: Array<Any?> ->
                                    val qazos = args[0] as List<QazoEntity>
                                    val totalRemaining = args[1] as Int?
                                    val streak = args[2] as StreakEntity?
                                    val name = args[3] as String
                                    val target = args[4] as Int
                                    val todayCompleted = args[5] as Int
                                    val location = args[6] as String

                                    if (qazos.isEmpty()) {
                                        // ✅ Onboarding tugagan, lekin DB hali
                                        // to'lmagan bo'lishi mumkin — bu holat
                                        // qisqa muddatli (race condition), shuning
                                        // uchun bu yerda isLoading=true qoldirish
                                        // to'g'ri, chunki tez orada to'ladi.
                                        DashboardUiState(isLoading = true)
                                    } else {
                                        buildUiState(
                                            qazos = qazos,
                                            totalRemaining = totalRemaining ?: 0,
                                            streak = streak,
                                            todayCompleted = todayCompleted,
                                            userName = name,
                                            target = target,
                                            timerState = timerState,
                                            dto = timesDto,
                                            locationName = location,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    .flowOn(Dispatchers.Default)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardUiState(isLoading = true),
        )


    fun onMarkDone(type: NamozType) {
        viewModelScope.launch(Dispatchers.IO) { repo.markQazoDone(type) }
    }

    fun onMarkMultipleQazos(selectedQazos: Map<NamozType, Int>) {
        viewModelScope.launch(Dispatchers.IO) {
            selectedQazos.forEach { (type, count) ->
                repeat(count) { repo.markQazoDone(type) }
            }
        }
    }

    fun onUndo(type: NamozType) {
        viewModelScope.launch(Dispatchers.IO) { repo.undoLastQazo(type) }
    }

    fun onToggleTodayPrayer(type: NamozType, completed: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val todayStr = LocalDate.now().format(dateFormatter)
            if (completed) {
                repo.markQazoDoneForDate(type, todayStr)
                repo.markTodayPrayerDone(type)
            } else {
                repo.undoLastQazo(type)
                repo.unmarkTodayPrayerDone(type)
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // METRIKA VA UI HOLATINI QURISH
    // ─────────────────────────────────────────────────────────────────────────

    private fun buildUiState(
        qazos: List<QazoEntity>,
        totalRemaining: Int,
        streak: StreakEntity?,
        todayCompleted: Int,
        userName: String,
        target: Int,
        timerState: CountdownState,
        dto: PrayerTimesDto,
        locationName: String,
    ): DashboardUiState {

        val safeTarget = target.coerceAtLeast(1)

        val daysToFinish = if (totalRemaining > 0) {
            (totalRemaining.toDouble() / safeTarget).coerceAtLeast(1.0).toLong()
        } else 0L

        val finishDate = if (totalRemaining > 0) LocalDate.now().plusDays(daysToFinish) else null
        val finishDateFormatted = finishDate?.let {
            if (it.year == LocalDate.now().year) it.format(DateTimeFormatter.ofPattern("d-MMM"))
            else it.format(DateTimeFormatter.ofPattern("d-MMM, yyyy"))
        } ?: "—"

        val totalRead = qazos.sumOf { it.readDays }
        val totalAllTime = totalRemaining + totalRead

        val todayStr = LocalDate.now().format(dateFormatter)
        val yesterdayStr = LocalDate.now().minusDays(1).format(dateFormatter)

        val isStreakAlive = streak != null && streak.lastCompletedDate.isNotEmpty() &&
                (streak.lastCompletedDate == todayStr || streak.lastCompletedDate == yesterdayStr)

        val currentPrayerType = timerState.currentPrayerType

        return DashboardUiState(
            isLoading = false,
            userName = userName.ifBlank { "Samandar" },
            streakDays = if (isStreakAlive) streak?.currentStreak ?: 0 else 0,
            isStreakActive = streak?.isStreakActive ?: false,

            nextPrayerName = timerState.nextPrayerName,
            nextPrayerCountdown = timerState.countdownText,
            currentPrayerProgress = timerState.progress,
            currentPrayerStart = timerState.startTime,
            nextPrayerEnd = timerState.endTime,
            hijriDateStr = buildHijriDateLabel(),
            locationName = locationName,
            heroPrayerTimes = buildHeroPrayerTimes(dto),
            activePrayerKey = timerState.nextPrayerName.toHeroKey(),

            totalRemaining = totalRemaining,
            totalRead = totalRead,
            totalQazos = totalAllTime,
            estimatedFinishYear = finishDateFormatted,
            todayCompleted = todayCompleted,
            dailyTarget = safeTarget,
            qazoRows = buildQazoRows(qazos),
            todayPrayerRows = buildTodayRows(qazos, currentPrayerType),
            weeklyData = buildWeeklyData(todayCompleted, safeTarget),
        )
    }

    private fun buildHeroPrayerTimes(dto: PrayerTimesDto): List<PrayerTimeItem> = listOf(
        PrayerTimeItem(key = "bomdod", label = "Bomdod", time = dto.bomdod, iconRes = NamozType.BOMDOD.icon()),
        PrayerTimeItem(key = "quyosh", label = "Quyosh", time = dto.quyosh, iconRes = NamozType.PESHIN.icon()),
        PrayerTimeItem(key = "peshin", label = "Peshin", time = dto.peshin, iconRes = NamozType.PESHIN.icon()),
        PrayerTimeItem(key = "asr", label = "Asr", time = dto.asr, iconRes = NamozType.ASR.icon()),
        PrayerTimeItem(key = "shom", label = "Shom", time = dto.shom, iconRes = NamozType.SHOM.icon()),
        PrayerTimeItem(key = "xufton", label = "Xufton", time = dto.xufton, iconRes = NamozType.XUFTON.icon()),
    )

    private fun buildHijriDateLabel(): String {
        // TODO: agar hijriy sana konvertoringiz bo'lsa shu joyga ulang.
        return "1448 Safar, 12"
    }

    private fun buildTodayRows(
        qazos: List<QazoEntity>,
        currentPrayerType: NamozType?,
    ): List<TodayPrayerRowState> =
        NamozType.entries.map { type ->
            val isCompleted = qazos.find { it.namozType == type }?.isTodayDone ?: false
            TodayPrayerRowState(
                namozType = type,
                displayName = type.displayName(),
                icon = type.icon(),
                isCompletedToday = isCompleted,
                isCurrentPrayer = type == currentPrayerType && !isCompleted,
            )
        }

    private fun buildQazoRows(qazos: List<QazoEntity>): List<QazoRowState> =
        qazos
            .sortedBy { it.namozType.ordinal }
            .map { entity ->
                QazoRowState(
                    namozType = entity.namozType,
                    displayName = entity.namozType.displayName(),
                    remaining = (entity.totalDays - entity.readDays).coerceAtLeast(0),
                )
            }

    private fun buildWeeklyData(todayCompleted: Int, target: Int): List<WeekDayUiState> {
        val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val todayIndex = (LocalDate.now().dayOfWeek.value - 1).coerceIn(0, 6)
        val sampleCompleted = listOf(3, 4, 2, 5, 3, 4, 3)

        return dayLabels.mapIndexed { i, label ->
            WeekDayUiState(
                label = label,
                completed = if (i == todayIndex) todayCompleted else sampleCompleted[i],
                total = target,
                isToday = i == todayIndex,
            )
        }
    }

    fun getRakatForType(type: NamozType): Int = when (type) {
        NamozType.BOMDOD -> 2
        NamozType.PESHIN -> 4
        NamozType.ASR -> 4
        NamozType.SHOM -> 3
        NamozType.XUFTON -> 4
        NamozType.VITR -> 3
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// EXTENSION FUNKSIYALAR
// ─────────────────────────────────────────────────────────────────────────────

fun NamozType.displayName(): String = when (this) {
    NamozType.BOMDOD -> "Bomdod"
    NamozType.PESHIN -> "Peshin"
    NamozType.ASR -> "Asr"
    NamozType.SHOM -> "Shom"
    NamozType.XUFTON -> "Xufton"
    NamozType.VITR -> "Vitr"
}

fun NamozType.gridDisplayName(): String = when (this) {
    NamozType.BOMDOD -> "Fajr"
    NamozType.PESHIN -> "Dhuhr"
    NamozType.ASR -> "Asr"
    NamozType.SHOM -> "Maghrib"
    NamozType.XUFTON -> "Isha"
    NamozType.VITR -> "Witr"
}

fun NamozType.toShortName(): String = when (this) {
    NamozType.BOMDOD -> "BOMDOD"
    NamozType.PESHIN -> "PESHIN"
    NamozType.ASR -> "ASR"
    NamozType.SHOM -> "SHOM"
    NamozType.XUFTON -> "XUFTON"
    NamozType.VITR -> "VITR"
}

@DrawableRes
fun NamozType.icon(): Int = when (this) {
    NamozType.BOMDOD -> R.drawable.bomdod_ic
    NamozType.PESHIN -> R.drawable.peshin2_ic
    NamozType.ASR -> R.drawable.asr2_ic
    NamozType.SHOM -> R.drawable.shom2_ic
    NamozType.XUFTON -> R.drawable.hufton2_ic
    NamozType.VITR -> R.drawable.vitr2_ic
}

/**
 * `UzbekRegion` enum'ini foydalanuvchiga ko'rsatiladigan o'zbekcha nomga
 * o'giradi. ⚠️ `UzbekRegion` klassi menga ko'rsatilmagan — agar unda
 * allaqachon "displayName" yoki "uzName" kabi maydon bo'lsa, shu extension'ni
 * OLIB TASHLANG va to'g'ridan-to'g'ri o'shani ishlating:
 *   userPreferences.selectedRegion.map { it.uzName }
 *
 * Hozircha `region.key`dan (masalan "tashkent") chiroyli sarlavha yasaydi —
 * kamida crash bo'lmasligi uchun xavfsiz variant.
 */
fun UzbekRegion.displayName(): String =
    this.key
        .replace('_', ' ')
        .split(' ')
        .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }

private fun String.toHeroKey(): String = when (this.trim().lowercase()) {
    "bomdod" -> "bomdod"
    "quyosh chiqishi", "quyosh" -> "quyosh"
    "peshin" -> "peshin"
    "asr" -> "asr"
    "shom" -> "shom"
    "xufton", "vitr" -> "xufton"
    else -> ""
}

fun String.toNamozTypeOrNull(): NamozType? = when (this.trim().lowercase()) {
    "bomdod" -> NamozType.BOMDOD
    "peshin" -> NamozType.PESHIN
    "asr" -> NamozType.ASR
    "shom" -> NamozType.SHOM
    "xufton", "hufton" -> NamozType.XUFTON
    "vitr" -> NamozType.VITR
    else -> null
}