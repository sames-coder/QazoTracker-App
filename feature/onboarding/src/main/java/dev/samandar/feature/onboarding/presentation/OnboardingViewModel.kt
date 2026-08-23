package dev.samandar.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.repository.QazoRepository
import dev.samandar.feature.onboarding.domain.model.OnboardingInput
import dev.samandar.feature.onboarding.domain.usecase.CalculateQazoUseCase
import dev.samandar.feature.onboarding.domain.usecase.SaveQazoProgressUseCase
import dev.samandar.feature.onboarding.domain.usecase.SaveUserProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val calculateQazoUseCase: CalculateQazoUseCase,
    private val saveQazoProgressUseCase: SaveQazoProgressUseCase,
    private val saveUserProfileUseCase: SaveUserProfileUseCase,
    private val userPreferences: UserPreferences,
    private val qazoRepository: QazoRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    // Balog'at yoshi (namoz farz bo'lish yoshi) — jinsga qarab standart taklif
    private fun defaultBaloghatAgeYears(isMale: Boolean) = if (isMale) 12L else 9L

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            is OnboardingEvent.NameChanged ->
                _uiState.update { it.copy(name = event.name, nameError = null) }

            is OnboardingEvent.GenderSelected -> {
                _uiState.update { state ->
                    val newState = state.copy(isMale = event.isMale)
                    // Foydalanuvchi balog'at sanasini o'zi tanlamagan bo'lsa,
                    // jins o'zgarganda taklifni qayta hisoblaymiz
                    if (!state.isBaloghatManuallySet && state.birthDate != null) {
                        newState.copy(
                            baloghatDate = state.birthDate.plusYears(defaultBaloghatAgeYears(event.isMale)),
                        )
                    } else newState
                }
            }

            is OnboardingEvent.BirthDateChanged -> {
                _uiState.update { state ->
                    val newState = state.copy(birthDate = event.date, birthDateError = null)
                    // Balog'at sanasi hali qo'lda tanlanmagan bo'lsa — avtomatik taklif
                    if (!state.isBaloghatManuallySet) {
                        newState.copy(
                            baloghatDate = event.date.plusYears(defaultBaloghatAgeYears(state.isMale)),
                        )
                    } else newState
                }
            }

            is OnboardingEvent.BaloghatDateChanged ->
                _uiState.update {
                    it.copy(
                        baloghatDate = event.date,
                        baloghatDateError = null,
                        isBaloghatManuallySet = true, // ← endi avtomatik qayta hisoblanmaydi
                    )
                }

            is OnboardingEvent.StartPrayingDateChanged ->
                _uiState.update { it.copy(startPrayingDate = event.date, startPrayingDateError = null) }

            is OnboardingEvent.DailyTargetChanged ->
                _uiState.update { it.copy(dailyTarget = event.target) }

            OnboardingEvent.NextStepClicked -> handleNextStep()
            OnboardingEvent.PreviousStepClicked -> handlePreviousStep()
            OnboardingEvent.CompleteOnboarding -> saveAndComplete()
        }
    }

    private fun handleNextStep() {
        when (_uiState.value.currentStep) {
            1 -> _uiState.update { it.copy(currentStep = 2) }
            2 -> if (validateInputs()) calculateAndProceed()
        }
    }

    private fun handlePreviousStep() {
        _uiState.update { it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(1)) }
    }

    private fun calculateAndProceed() {
        val state = _uiState.value
        val input = OnboardingInput(
            name = state.name,
            isMale = state.isMale,
            birthDate = requireNotNull(state.birthDate),
            baloghatDate = requireNotNull(state.baloghatDate),
            startPrayingDate = requireNotNull(state.startPrayingDate),
            dailyTarget = state.dailyTarget,
        )
        val qazoList = calculateQazoUseCase.execute(input)
        _uiState.update { it.copy(calculatedQazoList = qazoList, currentStep = 3) }
    }

    private fun saveAndComplete() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val state = _uiState.value

                saveUserProfileUseCase.execute(state.name, state.isMale, state.dailyTarget)
                saveQazoProgressUseCase.execute(state.calculatedQazoList)

                userPreferences.saveOnboardingData(
                    name = state.name,
                    isMale = state.isMale,
                    dailyTarget = state.dailyTarget,
                    birthDate = requireNotNull(state.birthDate),
                    baloghatDate = requireNotNull(state.baloghatDate),
                    startPrayingDate = requireNotNull(state.startPrayingDate),
                )

                userPreferences.saveOnboardingStatus(true)
                qazoRepository.resyncCalendarStatuses()

                _uiState.update { it.copy(isLoading = false, isSaveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun validateInputs(): Boolean {
        val state = _uiState.value
        val today = LocalDate.now()
        val minBaloghatAge = defaultBaloghatAgeYears(state.isMale)

        _uiState.update {
            it.copy(
                nameError = null,
                birthDateError = null,
                baloghatDateError = null,
                startPrayingDateError = null,
            )
        }

        var hasError = false

        if (state.name.isBlank()) {
            _uiState.update { it.copy(nameError = "Ismingizni kiriting") }
            hasError = true
        }

        val birthDate = state.birthDate
        if (birthDate == null || birthDate.isAfter(today.minusYears(5)) || birthDate.isBefore(LocalDate.of(1930, 1, 1))) {
            _uiState.update { it.copy(birthDateError = "Yaroqli tug'ilgan sanani tanlang") }
            hasError = true
        }

        val baloghatDate = state.baloghatDate
        val minBaloghatDate = birthDate?.plusYears(minBaloghatAge)
        when {
            baloghatDate == null -> {
                _uiState.update { it.copy(baloghatDateError = "Balog'at sanasini tanlang") }
                hasError = true
            }
            minBaloghatDate != null && baloghatDate.isBefore(minBaloghatDate) -> {
                _uiState.update { it.copy(baloghatDateError = "Balog'at yoshi kamida $minBaloghatAge bo'lishi kerak") }
                hasError = true
            }
            baloghatDate.isAfter(today) -> {
                _uiState.update { it.copy(baloghatDateError = "Kelajak sanani tanlab bo'lmaydi") }
                hasError = true
            }
        }

        val startPrayingDate = state.startPrayingDate
        when {
            startPrayingDate == null -> {
                _uiState.update { it.copy(startPrayingDateError = "Namoz boshlagan sanani tanlang") }
                hasError = true
            }
            baloghatDate != null && startPrayingDate.isBefore(baloghatDate) -> {
                _uiState.update { it.copy(startPrayingDateError = "Balog'atga yetmasdan namoz o'qib bo'lmaydi") }
                hasError = true
            }
            startPrayingDate.isAfter(today) -> {
                _uiState.update { it.copy(startPrayingDateError = "Kelajak sanani tanlab bo'lmaydi") }
                hasError = true
            }
        }

        return !hasError
    }
}