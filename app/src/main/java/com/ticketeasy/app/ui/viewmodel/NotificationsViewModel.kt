package com.ticketeasy.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ticketeasy.app.data.model.AppNotification
import com.ticketeasy.app.data.repository.NotificationsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Manages in-app notifications and unread count. */
class NotificationsViewModel(private val repository: NotificationsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    fun loadNotifications(userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            refreshData(userId)
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun refreshData(userId: Long) {
        try {
            val notifications = repository.getNotifications(userId)
            val unreadCount = repository.getUnreadCount(userId) // Updates unread count.
            _uiState.update { it.copy(notifications = notifications, unreadCount = unreadCount) }
        } catch (e: Exception) {
            _uiState.update { it.copy(error = "Failed to load notifications: ${e.message}") }
        }
    }

    fun markAsRead(userId: Long, notificationId: Long) {
        viewModelScope.launch {
            repository.markAsRead(notificationId)
            refreshData(userId)
        }
    }

    fun markAllAsRead(userId: Long) {
        viewModelScope.launch {
            repository.markAllAsRead(userId)
            refreshData(userId)
        }
    }

    fun clearState() {
        _uiState.value = NotificationsUiState()
    }

    class Factory(private val repository: NotificationsRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(NotificationsViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return NotificationsViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

data class NotificationsUiState(
    val isLoading: Boolean = false,
    val notifications: List<AppNotification> = emptyList(),
    val unreadCount: Int = 0,
    val error: String? = null
)
