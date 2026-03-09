package com.simats.localfoodies.models

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object NotificationRepository {
    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()
    
    // Track the last order ID we've notified about to avoid duplicates
    var lastOrderId: Int = -1
    var lastReviewCount: Int = -1

    fun getUnreadCount(): Int = _notifications.value.count { !it.isRead }

    fun addNotification(notification: Notification) {
        val currentList = _notifications.value.toMutableList()
        currentList.add(0, notification)
        _notifications.value = currentList
    }

    fun clearAll() {
        _notifications.value = emptyList()
    }

    fun markAsRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
    }
}
