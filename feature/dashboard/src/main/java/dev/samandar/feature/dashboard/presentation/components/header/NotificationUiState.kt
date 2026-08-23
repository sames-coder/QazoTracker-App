package dev.samandar.feature.dashboard.presentation.components.header



// Ekranning barcha vizual holatlari
sealed interface NotificationUiState {
    data object Loading : NotificationUiState
    data class Success(val list: List<NotificationItem>) : NotificationUiState
    data class Error(val message: String) : NotificationUiState
}

// Foydalanuvchi tomonidan bo'ladigan harakatlar (Intent / Events)
sealed interface NotificationUiEvent {
    data class MarkAsRead(val id: String) : NotificationUiEvent
    data object ClearAll : NotificationUiEvent
    data object Refresh : NotificationUiEvent
}