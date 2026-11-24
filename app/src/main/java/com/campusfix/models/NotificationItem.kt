package com.campusfix.models

/**
 * Represents a simulated in-app notification regarding complaint status or campus alerts.
 */
data class NotificationItem(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    var isRead: Boolean = false,
    val complaintId: String? = null
)
