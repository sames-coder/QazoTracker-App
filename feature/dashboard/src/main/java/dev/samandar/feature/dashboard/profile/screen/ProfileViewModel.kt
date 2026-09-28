package dev.samandar.feature.dashboard.profile.screen

import android.content.Context
import androidx.activity.result.IntentSenderRequest
import androidx.room.withTransaction
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.samandar.core.database.UserPreferences
import dev.samandar.core.database.QazoDatabase
import dev.samandar.feature.dashboard.profile.backup.GoogleDriveBackupRepository
import dev.samandar.feature.dashboard.profile.state.ProfileUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val database: QazoDatabase,
    private val backupRepository: GoogleDriveBackupRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    private val _authorizationIntent = MutableSharedFlow<IntentSenderRequest>()
    val authorizationIntent = _authorizationIntent.asSharedFlow()
    private val _googleSignInIntent = MutableSharedFlow<android.content.Intent>()
    val googleSignInIntent = _googleSignInIntent.asSharedFlow()
    private val _restartOnboarding = MutableSharedFlow<Unit>()
    val restartOnboarding = _restartOnboarding.asSharedFlow()
    private val backupInProgress = MutableStateFlow(false)
    private val backupMessage = MutableStateFlow<String?>(null)
    private var pendingDriveAction = DriveAction.CONNECT

    private val googleAccountState = combine(
        userPreferences.userEmail,
        userPreferences.userPhotoUrl,
        userPreferences.isGoogleDriveConnected,
    ) { email, photoUrl, connected -> GoogleAccountState(email, photoUrl, connected) }

    private val preferencesState = combine(
        userPreferences.userName,
        userPreferences.userIsMale,
        userPreferences.dailyTarget,
        userPreferences.isDarkMode,
        googleAccountState,
    ) { name, isMale, target, darkMode, account ->
        PreferencesState(name, isMale, target, darkMode, account)
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        preferencesState,
        backupInProgress,
        backupMessage,
    ) { preferences, inProgress, message ->
        ProfileUiState(
            isLoading = false,
            userName = preferences.name.ifBlank { "Foydalanuvchi" },
            userEmail = preferences.account.email,
            userPhotoUrl = preferences.account.photoUrl,
            isGoogleDriveConnected = preferences.account.connected,
            userIsMale = preferences.isMale,
            isDarkMode = preferences.darkMode,
            dailyTarget = if (preferences.target <= 0) 3 else preferences.target,
            appVersion = "1.0.0 (2026)",
            isBackupInProgress = inProgress,
            backupMessage = message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(isLoading = true)
    )

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setDarkMode(enabled)
        }
    }

    fun updateDailyTarget(newTarget: Int) {
        viewModelScope.launch {
            userPreferences.setDailyTarget(newTarget)
        }
    }

    fun updateUserName(newName: String) {
        viewModelScope.launch {
            userPreferences.setUserName(newName)
        }
    }

    fun updateProfile(name: String, isMale: Boolean) {
        viewModelScope.launch {
            userPreferences.saveUserProfile(
                name = name,
                isMale = isMale,
                dailyTarget = uiState.value.dailyTarget,
            )
        }
    }

    fun connectGoogleDrive() {
        pendingDriveAction = DriveAction.CONNECT
        viewModelScope.launch { _googleSignInIntent.emit(googleSignInClient.signInIntent) }
    }

    fun createGoogleDriveBackup() = authorizeFor(DriveAction.BACKUP)

    fun restoreGoogleDriveBackup() = authorizeFor(DriveAction.RESTORE)

    fun dismissBackupMessage() { backupMessage.value = null }

    fun handleGoogleSignIn(data: android.content.Intent?) {
        runCatching {
            GoogleSignIn.getSignedInAccountFromIntent(data)
                .getResult(com.google.android.gms.common.api.ApiException::class.java)
        }.onSuccess { account ->
            val email = account.email
            if (email.isNullOrBlank()) {
                backupMessage.value = "Google hisob emaili olinmadi. Qayta urinib ko'ring."
            } else {
                viewModelScope.launch {
                    userPreferences.saveGoogleDriveAccount(email, account.photoUrl?.toString())
                    authorizeFor(DriveAction.CONNECT)
                }
            }
        }.onFailure {
            backupMessage.value = "Google hisobiga kirish bajarilmadi. Qayta urinib ko'ring."
        }
    }

    fun disconnectGoogleDrive() {
        viewModelScope.launch {
            googleSignInClient.signOut()
            userPreferences.clearGoogleDriveAccount()
            backupMessage.value = "Google Drive uzildi. Lokal qazo ma'lumotlaringiz saqlanib qoldi."
        }
    }

    /** Lokal ma'lumotlarni atomik tozalab, foydalanuvchini yangi onboardingga qaytaradi. */
    fun restartOnboarding() {
        viewModelScope.launch {
            database.withTransaction {
                database.qazoLogAndStreakDao().clearLogs()
                database.qazoLogAndStreakDao().clearStreak()
                database.qazoCalendarDao().clearAll()
                database.qazoDao().clearAll()
            }
            googleSignInClient.signOut()
            userPreferences.clearAll()
            _restartOnboarding.emit(Unit)
        }
    }

    private fun authorizeFor(action: DriveAction) {
        pendingDriveAction = action
        backupMessage.value = null
        if (action != DriveAction.CONNECT) backupInProgress.value = true
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope("https://www.googleapis.com/auth/drive.appdata")))
            .build()
        Identity.getAuthorizationClient(context).authorize(request)
            .addOnSuccessListener { result ->
                result.pendingIntent?.let { pendingIntent ->
                    viewModelScope.launch {
                        _authorizationIntent.emit(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
                    }
                } ?: handleAuthorizedResult(result)
            }
            .addOnFailureListener { error ->
                backupInProgress.value = false
                backupMessage.value = "Google ruxsati olinmadi: ${error.localizedMessage ?: "noma'lum xato"}"
            }
    }

    fun handleGoogleAuthorization(data: android.content.Intent?) {
        if (data == null) return
        runCatching { Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(data) }
            .onSuccess(::handleAuthorizedResult)
            .onFailure {
                backupInProgress.value = false
                backupMessage.value = "Google ruxsati yakunlanmadi. Qayta urinib ko'ring."
            }
    }

    private fun handleAuthorizedResult(result: com.google.android.gms.auth.api.identity.AuthorizationResult) {
        val email = result.toGoogleSignInAccount()?.email
        viewModelScope.launch {
            when (pendingDriveAction) {
                DriveAction.CONNECT -> backupMessage.value = "Google Drive muvaffaqiyatli ulandi."
                DriveAction.BACKUP -> runBackup(result.accessToken)
                DriveAction.RESTORE -> runRestore(result.accessToken)
            }
        }
    }

    private suspend fun runBackup(accessToken: String?) {
        val result = accessToken?.let { backupRepository.upload(it) }
        backupInProgress.value = false
        backupMessage.value = result?.fold(
            onSuccess = { "Backup Google Drive'ga saqlandi." },
            onFailure = { "Backup saqlanmadi: ${it.localizedMessage ?: "noma'lum xato"}" },
        ) ?: "Google access token olinmadi. Qayta urinib ko'ring."
    }

    private suspend fun runRestore(accessToken: String?) {
        val result = accessToken?.let { backupRepository.restore(it) }
        backupInProgress.value = false
        backupMessage.value = result?.fold(
            onSuccess = { "Backup tiklandi. Ma'lumotlaringiz yangilandi." },
            onFailure = { "Tiklash bajarilmadi: ${it.localizedMessage ?: "noma'lum xato"}" },
        ) ?: "Google access token olinmadi. Qayta urinib ko'ring."
    }

    private data class PreferencesState(
        val name: String,
        val isMale: Boolean,
        val target: Int,
        val darkMode: Boolean,
        val account: GoogleAccountState,
    )

    private data class GoogleAccountState(val email: String, val photoUrl: String, val connected: Boolean)

    private val googleSignInClient by lazy {
        GoogleSignIn.getClient(
            context,
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail().build(),
        )
    }

    private enum class DriveAction { CONNECT, BACKUP, RESTORE }
}
