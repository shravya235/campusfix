package com.campusfix.models

/**
 * A student's in-app complaint status notification.
 */
data class NotificationItem(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    var isRead: Boolean = false,
    val complaintId: String? = null
)
