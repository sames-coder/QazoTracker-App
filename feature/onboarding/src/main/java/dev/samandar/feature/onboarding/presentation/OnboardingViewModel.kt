package dev.samandar.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.calculation.OnboardingInput
import dev.samandar.core.database.repository.QazoRepository
import dev.samandar.feature.dashboard.profile.backup.GoogleDriveBackupRepository
import android.content.Context
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.feature.onboarding.domain.usecase.CalculateQazoUseCase
import dev.samandar.feature.onboarding.domain.usecase.SaveQazoProgressUseCase
import dev.samandar.feature.onboarding.domain.usecase.SaveUserProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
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
    private val backupRepository: GoogleDriveBackupRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()
    private val _googleSignInIntent = MutableSharedFlow<android.content.Intent>()
    val googleSignInIntent = _googleSignInIntent.asSharedFlow()
    private val _authorizationIntent = MutableSharedFlow<IntentSenderRequest>()
    val authorizationIntent = _authorizationIntent.asSharedFlow()

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            // ── STEP 2 ───────────────────────────────────────────────────
            is OnboardingEvent.NameChanged ->
                _uiState.update { it.copy(name = event.name, nameError = null) }

            is OnboardingEvent.GenderSelected -> {
                _uiState.update { it.copy(isMale = event.isMale) }
            }

            is OnboardingEvent.BirthDateChanged -> {
                _uiState.update { it.copy(birthDate = event.date, birthDateError = null) }
            }

            is OnboardingEvent.BaloghatDateChanged ->
                _uiState.update {
                    it.copy(
                        baloghatDate = event.date,
                        baloghatDateError = null,
                    )
                }

            is OnboardingEvent.StartPrayingDateChanged ->
                _uiState.update { it.copy(startPrayingDate = event.date, startPrayingDateError = null) }

            // ── STEP 3: Uzilish va oldingi qazolar ─────────────────────────
            is OnboardingEvent.InterruptionToggled ->
                _uiState.update {
                    it.copy(
                        hasInterruption = event.hasInterruption,
                        interruptionYears = if (event.hasInterruption) it.interruptionYears else 0,
                        interruptionMonths = if (event.hasInterruption) it.interruptionMonths else 0,
                    )
                }

            is OnboardingEvent.InterruptionPeriodChanged ->
                _uiState.update {
                    it.copy(
                        interruptionYears = event.years.coerceAtLeast(0),
                        interruptionMonths = event.months.coerceIn(0, 11),
                    )
                }

            is OnboardingEvent.PreAppQazoDaysChanged ->
                _uiState.update { it.copy(preAppQazoDays = event.days.coerceAtLeast(0)) }

            // ── STEP 3: Faqat ayollar ───────────────────────────────────────
            is OnboardingEvent.ExcusedPrayerDaysChanged ->
                _uiState.update { it.copy(excusedPrayerDays = event.days.coerceAtLeast(0)) }

            // ── STEP 3: Kunlik maqsad ───────────────────────────────────────
            is OnboardingEvent.DailyTargetChanged ->
                _uiState.update { it.copy(dailyTarget = event.target) }

            // ── NAVIGATION ───────────────────────────────────────────────────
            OnboardingEvent.NextStepClicked -> handleNextStep()
            OnboardingEvent.PreviousStepClicked -> handlePreviousStep()
            OnboardingEvent.CompleteOnboarding -> saveAndComplete()
        }
    }

    fun restoreFromGoogleDrive() {
        _uiState.update { it.copy(isDriveRestoreInProgress = true, saveError = null, restoreDialog = null) }
        // Har urinishda account picker chiqadi; bu qurilmaning Google hisobidan emas,
        // faqat QazoTrackerning Google sessiyasidan chiqadi.
        googleSignInClient.signOut().addOnCompleteListener {
            viewModelScope.launch { _googleSignInIntent.emit(googleSignInClient.signInIntent) }
        }
    }

    fun dismissRestoreDialog() = _uiState.update { it.copy(restoreDialog = null) }

    fun handleGoogleSignIn(data: android.content.Intent?) {
        runCatching {
            GoogleSignIn.getSignedInAccountFromIntent(data)
                .getResult(com.google.android.gms.common.api.ApiException::class.java)
        }.onSuccess { account ->
            val email = account.email
            if (email.isNullOrBlank()) restoreFailed("Google hisob emaili olinmadi. Qayta urinib ko'ring.")
            else viewModelScope.launch {
                userPreferences.saveGoogleDriveAccount(email, account.photoUrl?.toString())
                requestDriveAuthorization()
            }
        }.onFailure { restoreFailed("Google hisobiga kirish bajarilmadi. Qayta urinib ko'ring.") }
    }

    fun handleGoogleAuthorization(data: android.content.Intent?) {
        if (data == null) return restoreFailed("Google ruxsati yakunlanmadi.")
        runCatching { Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(data) }
            .onSuccess { result ->
                viewModelScope.launch {
                    val outcome = result.accessToken?.let { backupRepository.restore(it) }
                    if (outcome?.isSuccess == true) {
                        userPreferences.saveOnboardingStatus(true)
                        _uiState.update { it.copy(isDriveRestoreInProgress = false, isSaveSuccess = true) }
                    } else restoreFailed(outcome?.exceptionOrNull()?.localizedMessage ?: "Drive backup topilmadi yoki tiklab bo'lmadi.")
                }
            }
            .onFailure { restoreFailed("Google ruxsati olinmadi. Qayta urinib ko'ring.") }
    }

    private fun requestDriveAuthorization() {
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope("https://www.googleapis.com/auth/drive.appdata")))
            .build()
        Identity.getAuthorizationClient(context).authorize(request)
            .addOnSuccessListener { result ->
                result.pendingIntent?.let { pending ->
                    viewModelScope.launch { _authorizationIntent.emit(IntentSenderRequest.Builder(pending.intentSender).build()) }
                } ?: restoreWithToken(result.accessToken)
            }
            .addOnFailureListener { restoreFailed("Google Drive ruxsati olinmadi.") }
    }

    private fun restoreWithToken(token: String?) {
        viewModelScope.launch {
            val outcome = token?.let { backupRepository.restore(it) }
            if (outcome?.isSuccess == true) {
                userPreferences.saveOnboardingStatus(true)
                _uiState.update { it.copy(isDriveRestoreInProgress = false, isSaveSuccess = true) }
            } else restoreFailed(outcome?.exceptionOrNull()?.localizedMessage ?: "Drive backup topilmadi yoki tiklab bo'lmadi.")
        }
    }

    private fun restoreFailed(message: String) {
        val backupMissing = message.contains("backup topilmadi", ignoreCase = true)
        _uiState.update {
            it.copy(
                isDriveRestoreInProgress = false,
                restoreDialog = RestoreDialog(
                    title = if (backupMissing) "Backup topilmadi" else "Tiklash amalga oshmadi",
                    message = if (backupMissing) {
                        "Bu Google hisobida QazoTracker backupi yo‘q. Boshqa hisobni tanlab ko‘ring yoki yangi reja yarating."
                    } else {
                        "Backupni tiklashda muammo yuz berdi. Internetni tekshirib, qayta urinib ko‘ring."
                    },
                    canTryAnotherAccount = true,
                ),
            )
        }
    }

    private val googleSignInClient by lazy {
        GoogleSignIn.getClient(context, GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail().build())
    }

    private fun handleNextStep() {
        val state = _uiState.value
        when (state.currentStep) {
            1 -> _uiState.update { it.copy(currentStep = 2) }
            2 -> if (validateStep2()) _uiState.update { it.copy(currentStep = 3) }
            3 -> if (state.isStep3Valid) calculateAndProceed()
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
            interruptionDays = state.interruptionDays,
            preAppQazoDays = state.preAppQazoDays,
            excusedPrayerDays = state.excusedPrayerDays,
            dailyTarget = state.dailyTarget,
        )
        val qazoList = calculateQazoUseCase.execute(input)
        _uiState.update { it.copy(calculatedQazoList = qazoList, currentStep = 4) }
    }

    private fun saveAndComplete() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, saveError = null) }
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
                    interruptionDays = state.interruptionDays,
                    preAppQazoDays = state.preAppQazoDays,
                    excusedPrayerDays = state.excusedPrayerDays,
                )

                userPreferences.saveOnboardingStatus(true)
                qazoRepository.resyncCalendarStatuses()

                _uiState.update { it.copy(isLoading = false, isSaveSuccess = true) }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        saveError = "Ma'lumotlar saqlanmadi. Internet shart emas — iltimos, yana urinib ko'ring.",
                    )
                }
            }
        }
    }

    private fun validateStep2(): Boolean {
        val state = _uiState.value
        val today = LocalDate.now()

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
        when {
            baloghatDate == null -> {
                _uiState.update { it.copy(baloghatDateError = "Balog'at sanasini tanlang") }
                hasError = true
            }
            birthDate != null && baloghatDate.isBefore(birthDate) -> {
                _uiState.update { it.copy(baloghatDateError = "Balog'at sanasi tug'ilgan sanadan oldin bo'lmaydi") }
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
