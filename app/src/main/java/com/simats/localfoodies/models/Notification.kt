package com.simats.localfoodies.models

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val isRead: Boolean,
    val type: NotificationType
)

enum class NotificationType {
    ORDER, OFFER, SYSTEM, REVIEW, RATING
}
