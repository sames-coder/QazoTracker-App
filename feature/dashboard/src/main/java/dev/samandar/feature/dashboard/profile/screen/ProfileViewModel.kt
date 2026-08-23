package dev.samandar.feature.dashboard.profile.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.core.database.UserPreferences
import dev.samandar.feature.dashboard.profile.state.ProfileUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferences.userName,
        userPreferences.dailyTarget,
        userPreferences.isDarkMode
    ) { name, target, darkMode ->
        ProfileUiState(
            isLoading = false,
            userName = name.ifBlank { "Foydalanuvchi" },
            userEmail = "@qazotracker",
            isDarkMode = darkMode,
            dailyTarget = if (target <= 0) 3 else target,
            appVersion = "1.0.0 (2026)"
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
}