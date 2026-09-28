package dev.samandar.feature.dashboard.profile.state

/**
 * Profil ekrani uchun yagona haqiqat (Single Source of Truth).
 * Barcha switchlar, maqsadlar va ma'lumotlar shu yerda saqlanadi.
 */
data class ProfileUiState(
    // Identifikatsiya
    val userName: String = "Foydalanuvchi",
    val userEmail: String = "@qazotracker",
    val userPhotoUrl: String = "",
    val isGoogleDriveConnected: Boolean = false,
    val userIsMale: Boolean = true,
    val appVersion: String = "1.0.0 (2026)",

    // Notifications (Switchlar)
    val prayerReminders: Boolean = true,
    val dailyProgress: Boolean = true,
    val achievementAlerts: Boolean = false,
    val weeklyReport: Boolean = true,

    // Settings
    val dailyTarget: Int = 3,
    val isDarkMode: Boolean = false,
    val cloudSync: Boolean = true,

    // UI Status
    val isLoading: Boolean = false,

    // Drive holati — access token hech qachon UI state yoki DataStore'da saqlanmaydi.
    val isBackupInProgress: Boolean = false,
    val backupMessage: String? = null,


    val totalQazo: Int = 0,
    val completedQazo: Int = 0,
    val streakDays: Int = 0,
)
