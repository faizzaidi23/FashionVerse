package com.example.fashionverse.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashionverse.data.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val repository: NotificationsRepository = NotificationsRepository()
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    fun fetchNotifications() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                _notifications.value = repository.getNotifications()
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to load notifications"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchUnreadCount() {
        viewModelScope.launch {
            try {
                _unreadCount.value = repository.getUnreadCount()
            } catch (_: Exception) {
                // silently fail for badge count
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            try {
                repository.markAllAsRead()
                _notifications.value = _notifications.value.map { it.copy(read = true) }
                _unreadCount.value = 0
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to mark as read"
            }
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            try {
                repository.deleteNotification(notificationId)
                _notifications.value = _notifications.value.filter { it.id != notificationId }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to delete notification"
            }
        }
    }

    fun clearMessage() {
        _errorMessage.value = null
    }
}
