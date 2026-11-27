package com.campusfix.models

/**
 * Represents a campus infrastructure complaint.
 *
 * @property complaintId Unique identifier from MongoDB.
 * @property studentId UID of the student who submitted the complaint.
 * @property studentName Name of the reporting student.
 * @property title Brief title of the complaint.
 * @property description Detailed description.
 * @property category Category (e.g., "Broken Classroom Furniture").
 * @property imageUrl Protected photo reference (empty if no image).
 * @property status Current status: "Pending", "In Progress", or "Resolved".
 * @property location Campus location string.
 * @property createdAt Timestamp when the complaint was created (epoch millis).
 * @property updatedAt Timestamp of the last status update (epoch millis).
 */
data class Complaint(
    val complaintId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val imageUrl: String = "",
    val status: String = STATUS_PENDING,
    val location: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val statusHistory: List<StatusEvent>? = null
) {
    companion object {
        const val STATUS_PENDING = "Pending"
        const val STATUS_IN_PROGRESS = "In Progress"
        const val STATUS_RESOLVED = "Resolved"
        val STATUSES = listOf(STATUS_PENDING, STATUS_IN_PROGRESS, STATUS_RESOLVED)
    }
}

data class StatusEvent(val status: String, val changedAt: Long)
