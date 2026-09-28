package dev.samandar.feature.dashboard.presentation.components.header

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    // private val repository: NotificationRepository // Real loyihada inject qilinadi
) : ViewModel() {



    private val _uiState = MutableStateFlow<NotificationUiState>(NotificationUiState.Loading)
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    // Lokal test ma'lumotlari ombori (Mock Data)
    private var mockNotifications = mutableListOf(
        NotificationItem(
            id = "1",
            title = "Bomdod vaqti kirdi",
            description = "Bomdod namozi vaqti kirdi. Qazo bo‘lishidan oldin ado etishni unutmang.",
            timestamp = "Bugun, 04:12",
            type = NotificationType.REMINDER,
            isRead = false
        ),
        NotificationItem(
            id = "2",
            title = "Mashalloh, ajoyib natija! 🎉",
            description = "Siz ketma-ket 5 kun qazolaringizni qoldirmasdan kamaytirdingiz. Baraka toping!",
            timestamp = "Kecha, 21:30",
            type = NotificationType.MOTIVATION,
            isRead = false
        ),
        NotificationItem(
            id = "3",
            title = "Tizim yangilanishi (v1.2.0)",
            description = "Ilovaga Qibla kompasi va yangi chiroyli widgetlar qo‘shildi. Yangilab oling.",
            timestamp = "2 kun oldin",
            type = NotificationType.SYSTEM,
            isRead = true
        )
    )

    init {
        loadNotifications()
    }

    fun onEvent(event: NotificationUiEvent) {
        when (event) {
            is NotificationUiEvent.MarkAsRead -> markAsRead(event.id)
            is NotificationUiEvent.ClearAll -> clearAllNotifications()
            is NotificationUiEvent.Refresh -> loadNotifications()
        }
    }

    private fun loadNotifications() {
        viewModelScope.launch(CoroutineName("LoadNotificationsWorker")) {
            _uiState.value = NotificationUiState.Loading
            delay(800)
            _uiState.value = NotificationUiState.Success(mockNotifications.toList())
        }
    }

    private fun markAsRead(id: String) {
        viewModelScope.launch {
            val index = mockNotifications.indexOfFirst { it.id == id }
            if (index != -1) {
                // Ob'ektni immutable qoidasiga ko'ra nusxalab yangilaymiz
                mockNotifications[index] = mockNotifications[index].copy(isRead = true)
                _uiState.value = NotificationUiState.Success(mockNotifications.toList())
            }
        }
    }

    private fun clearAllNotifications() {
        viewModelScope.launch {
            mockNotifications.clear()
            _uiState.value = NotificationUiState.Success(emptyList())
        }
    }
}