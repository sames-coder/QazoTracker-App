package dev.samandar.feature.prayertimes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.repository.QazoRepository
import dev.samandar.core.model.NamozType
import dev.samandar.core.model.UzbekRegion
import dev.samandar.feature.dashboard.domain.usecase.CountdownState
import dev.samandar.feature.dashboard.domain.usecase.GetCountdownUseCase
import dev.samandar.network.dto.PrayerTimesDto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

/** Ro'yxatdagi bitta qator: Bomdod / Quyosh / Peshin / Asr / Shom / Xufton */
data class PrayerTimeRowUi(
    val namozType: NamozType?,   // "Quyosh chiqishi" kabi maxsus qatorlar uchun null
    val label: String,
    val time: String,
    val isReminderOn: Boolean,
    val isCurrent: Boolean,      // hozir shu vaqt oralig'idamiz
    val isPassed: Boolean,       // bugun allaqachon o'tib ketgan
)

data class PrayerTimesUiState(
    val isLoading: Boolean = true,
    val region: UzbekRegion = UzbekRegion.DEFAULT,
    val availableRegions: List<UzbekRegion> = UzbekRegion.entries,
    val selectedDate: LocalDate = LocalDate.now(),
    val weekDayAndGregorianText: String = "",   // "Yakshanba, 26 Iyul"
    val hijriDateText: String = "",             // "12 Safar, 1448"
    val rows: List<PrayerTimeRowUi> = emptyList(),
    val showRegionSheet: Boolean = false,
)

/**
 * DIQQAT: "hozir qaysi vaqt oralig'idamiz" holati bu yerda QAYTA HISOBLANMAYDI —
 * bu vazifa allaqachon [GetCountdownUseCase] tomonidan har soniyada bajarilyapti
 * (Dashboard'dagi Hero karta ham xuddi shu use case'dan foydalanadi). Shuning uchun
 * biz shunchaki uning natijasi — `CountdownState.nextPrayerName`dan foydalanib,
 * "keyingi chegara nomi"dan "hozirgi faol oraliq"ni chiqarib olamiz. Bu:
 *  1) parsing/now.isAfter/isBefore kodini ikki joyda yozishning oldini oladi,
 *  2) Dashboard va Namoz vaqtlari screeni har doim BIR XIL manbadan foydalanishini
 *     kafolatlaydi (masalan Dashboard "hozir Asr" desa, bu screen ham shunday deydi).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PrayerTimesViewModel @Inject constructor(
    private val repo: QazoRepository,
    private val userPreferences: UserPreferences,
    private val getCountdownUseCase: GetCountdownUseCase,
) : ViewModel() {

    private val uzbZone = ZoneId.of("Asia/Tashkent")
    private val weekDayFmt = DateTimeFormatter.ofPattern("EEEE, d-MMMM", Locale("uz"))

    private val selectedDate = MutableStateFlow(LocalDate.now(uzbZone))
    private val sheetVisible = MutableStateFlow(false)

    val uiState: StateFlow<PrayerTimesUiState> =
        combine(userPreferences.selectedRegion, selectedDate, sheetVisible) { region, date, sheet ->
            Triple(region, date, sheet)
        }.flatMapLatest { (region, date, sheet) ->
            repo.observePrayerTimes(region, date).flatMapLatest { dto ->
                val isToday = date == LocalDate.now(uzbZone)

                // Sana bugun bo'lmasa, har soniya emit qiladigan countdown
                // oqimini ishlatishning hojati yo'q — bekorga batareya
                // sarflamaslik uchun faqat "bugun" uchun ulaymiz.
                val countdownFlow: Flow<CountdownState?> =
                    if (isToday) getCountdownUseCase.execute(dto) else flowOf(null)

                countdownFlow.map { countdown -> buildUiState(dto, region, date, sheet, countdown) }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PrayerTimesUiState(isLoading = true),
        )

    fun onDateChange(dayDelta: Long) {
        selectedDate.update { it.plusDays(dayDelta) }
    }

    fun onOpenRegionSheet() = sheetVisible.update { true }
    fun onDismissRegionSheet() = sheetVisible.update { false }

    fun onRegionSelected(region: UzbekRegion) {
        viewModelScope.launch { userPreferences.setRegion(region) }
        sheetVisible.update { false }
    }

    fun onToggleReminder(row: PrayerTimeRowUi, enabled: Boolean) {
        viewModelScope.launch { repo.setReminderEnabled(row.namozType, enabled) }
    }

    private fun buildUiState(
        dto: PrayerTimesDto,
        region: UzbekRegion,
        date: LocalDate,
        sheetVisible: Boolean,
        countdown: CountdownState?,
    ): PrayerTimesUiState {
        // rows tartibi: 0=Bomdod 1=Quyosh 2=Peshin 3=Asr 4=Shom 5=Xufton
        val labels = listOf(
            NamozType.BOMDOD to "Bomdod",
            null to "Quyosh",
            NamozType.PESHIN to "Peshin",
            NamozType.ASR to "Asr",
            NamozType.SHOM to "Shom",
            NamozType.XUFTON to "Xufton",
        )
        val times = listOf(dto.bomdod, dto.quyosh, dto.peshin, dto.asr, dto.shom, dto.xufton)

        // GetCountdownUseCase har doim "KEYINGI chegara nomi"ni beradi
        // (masalan nextPrayerName == "Peshin" bo'lsa — demak hozir Quyoshdan
        // Peshingacha bo'lgan oraliqdamiz). Shundan "hozirgi faol qator indeksi"ni
        // chiqarib olamiz — hech qanday qo'lda LocalTime taqqoslash shart emas.
        val currentIndex = when (countdown?.nextPrayerName) {
            "Bomdod"            -> -1 // hali bomdoddan oldin — ro'yxatda hech narsa faol emas
            "Quyosh chiqishi"   -> 0  // Bomdod oralig'idamiz
            "Peshin"            -> 1  // Quyosh oralig'idamiz
            "Asr"               -> 2  // Peshin oralig'idamiz
            "Shom"              -> 3  // Asr oralig'idamiz
            "Xufton"            -> 4  // Shom oralig'idamiz
            "Vitr"              -> 5  // Xufton oralig'idamiz
            else                -> -1
        }

        val today = LocalDate.now(uzbZone)
        val rows = labels.mapIndexed { i, (type, label) ->
            val isPassed = when {
                date.isBefore(today) -> true
                date.isAfter(today)  -> false
                else                  -> currentIndex >= 0 && i < currentIndex
            }
            PrayerTimeRowUi(
                namozType = type,
                label = label,
                time = times[i],
                isReminderOn = type != null, // 🔧 MOSLASHTIRISH: haqiqiy saqlangan holatdan o'qing
                isCurrent = date == today && i == currentIndex,
                isPassed = isPassed,
            )
        }

        return PrayerTimesUiState(
            isLoading = false,
            region = region,
            selectedDate = date,
            weekDayAndGregorianText = date.format(weekDayFmt).replaceFirstChar { it.uppercase() },
            // 🔧 MOSLASHTIRISH: PrayerTimesDto'da hijriy sana maydoni yo'q —
            // mavjud Hijriy konvertoringiz bo'lsa shu yerda chaqiring, masalan:
            // hijriDateText = hijriConverter.toHijriText(date)
            hijriDateText = "",
            rows = rows,
            showRegionSheet = sheetVisible,
        )
    }
}