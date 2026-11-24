package com.campusfix.utils

import com.campusfix.models.Complaint
import com.campusfix.models.NotificationItem
import com.campusfix.models.User

/**
 * In-memory mock data store for frontend-only operation during development.
 *
 * Persists mock complaints, student/admin accounts, and simulated notifications
 * for the current application lifecycle without connecting to external backends.
 */
object MockDataStore {

    var isLoggedIn: Boolean = true

    // Pre-registered mock accounts
    val mockUsers: MutableList<User> = mutableListOf(
        User(
            uid = "NNM23CB053",
            name = "Alex Smith",
            email = "alex.smith@nmamit.in",
            role = Constants.ROLE_STUDENT,
            department = "Computer Science & Engineering"
        ),
        User(
            uid = "NNM24CS501",
            name = "Sarah Jenkins",
            email = "sarah.jenkins@nmamit.in",
            role = Constants.ROLE_STUDENT,
            department = "Electrical Engineering"
        ),
        User(
            uid = "NNM25BT019",
            name = "John Doe",
            email = "student@nmamit.in",
            role = Constants.ROLE_STUDENT,
            department = "Mechanical Engineering"
        ),
        User(
            uid = "ADM-2001",
            name = "Dr. Robert Vance",
            email = "admin@campus.edu",
            role = Constants.ROLE_ADMIN,
            department = "Facilities & Campus Operations"
        )
    )

    var currentUser: User = mockUsers[0]

    fun findUserByEmail(email: String, role: String? = null): User? {
        return mockUsers.find {
            it.email.equals(email.trim(), ignoreCase = true) &&
                    (role == null || it.role.equals(role.trim(), ignoreCase = true))
        }
    }

    fun registerUser(user: User) {
        val existingIndex = mockUsers.indexOfFirst { it.email.equals(user.email, ignoreCase = true) }
        if (existingIndex >= 0) {
            mockUsers[existingIndex] = user
        } else {
            mockUsers.add(user)
        }
        currentUser = user
        isLoggedIn = true
    }

    // Pre-populated sample complaints
    private val complaints: MutableList<Complaint> = mutableListOf(
        Complaint(
            complaintId = "CMP-1001",
            studentId = "NNM23CB053",
            studentName = "Alex Smith",
            title = "Faulty Projector in Hall 3B",
            description = "The ceiling projector flickers continuously and displays a heavy green tint during lectures.",
            category = "Projector & Equipment",
            imageUrl = "",
            status = Complaint.STATUS_PENDING,
            location = "Academic Block A — Room 302",
            createdAt = System.currentTimeMillis() - 86400000L * 2, // 2 days ago
            updatedAt = System.currentTimeMillis() - 86400000L * 2
        ),
        Complaint(
            complaintId = "CMP-1002",
            studentId = "NNM23CB053",
            studentName = "Alex Smith",
            title = "Broken Chair Armrest in Lab 204",
            description = "Desk chair armrest has completely snapped off, leaving sharp plastic edges exposed.",
            category = "Classroom Furniture",
            imageUrl = "",
            status = Complaint.STATUS_IN_PROGRESS,
            location = "Science Building — Lab 204",
            createdAt = System.currentTimeMillis() - 86400000L * 1, // 1 day ago
            updatedAt = System.currentTimeMillis() - 3600000L * 5
        ),
        Complaint(
            complaintId = "CMP-1003",
            studentId = "NNM23CB053",
            studentName = "Alex Smith",
            title = "Water Leakage Near Sink #2",
            description = "Continuous pipe leak near sink #2 creating a slip hazard on the washroom floor.",
            category = "Plumbing / Leakage",
            imageUrl = "",
            status = Complaint.STATUS_RESOLVED,
            location = "Student Union Center — 1st Floor Washroom",
            createdAt = System.currentTimeMillis() - 86400000L * 5, // 5 days ago
            updatedAt = System.currentTimeMillis() - 86400000L * 1
        ),
        Complaint(
            complaintId = "CMP-1004",
            studentId = "NNM23CB053",
            studentName = "Alex Smith",
            title = "Power Socket Not Working at Desk 12",
            description = "Electrical outlet under study desk 12 has no power output.",
            category = "Electrical",
            imageUrl = "",
            status = Complaint.STATUS_PENDING,
            location = "Central Library — Quiet Study Area",
            createdAt = System.currentTimeMillis() - 3600000L * 3, // 3 hours ago
            updatedAt = System.currentTimeMillis() - 3600000L * 3
        ),
        Complaint(
            complaintId = "CMP-1005",
            studentId = "NNM24CS501",
            studentName = "Sarah Jenkins",
            title = "HVAC Air Conditioner Leaking",
            description = "Split AC unit in Room 410 is dripping condensation water onto student laptops.",
            category = "Electrical",
            imageUrl = "",
            status = Complaint.STATUS_IN_PROGRESS,
            location = "Academic Block B — Room 410",
            createdAt = System.currentTimeMillis() - 86400000L * 3,
            updatedAt = System.currentTimeMillis() - 3600000L * 2
        ),
        Complaint(
            complaintId = "CMP-1006",
            studentId = "NNM25BT019",
            studentName = "John Doe",
            title = "Washroom Tap Spraying Water Excessively",
            description = "Aerator broken on third washbasin; high pressure spray wets clothes.",
            category = "Washroom",
            imageUrl = "",
            status = Complaint.STATUS_RESOLVED,
            location = "Sports Complex — Ground Floor Restroom",
            createdAt = System.currentTimeMillis() - 86400000L * 6,
            updatedAt = System.currentTimeMillis() - 86400000L * 2
        ),
        Complaint(
            complaintId = "CMP-1007",
            studentId = "NNM23CB053",
            studentName = "Alex Smith",
            title = "Broken Window Latch in Seminar Hall",
            description = "Window latch doesn't lock securely, rattling loudly during windy weather.",
            category = "Other Maintenance",
            imageUrl = "",
            status = Complaint.STATUS_PENDING,
            location = "Main Administration — Seminar Hall 1",
            createdAt = System.currentTimeMillis() - 3600000L * 7,
            updatedAt = System.currentTimeMillis() - 3600000L * 7
        )
    )

    // Simulated notifications
    private val notifications: MutableList<NotificationItem> = mutableListOf(
        NotificationItem(
            id = "NOTIF-1",
            title = "Technician Dispatched (CMP-1002)",
            message = "A campus carpentry technician has been assigned to inspect the broken chair in Lab 204.",
            timestamp = System.currentTimeMillis() - 3600000L * 4,
            isRead = false,
            complaintId = "CMP-1002"
        ),
        NotificationItem(
            id = "NOTIF-2",
            title = "Complaint Resolved (CMP-1003)",
            message = "Plumbing team has completed repair work for the water leak at Student Union Center.",
            timestamp = System.currentTimeMillis() - 86400000L * 1,
            isRead = false,
            complaintId = "CMP-1003"
        ),
        NotificationItem(
            id = "NOTIF-3",
            title = "Review in Progress (CMP-1005)",
            message = "Maintenance department received your AC complaint. Work order #WO-892 generated.",
            timestamp = System.currentTimeMillis() - 3600000L * 2,
            isRead = true,
            complaintId = "CMP-1005"
        ),
        NotificationItem(
            id = "NOTIF-4",
            title = "Welcome to Campus Fix",
            message = "Report campus facility problems instantly and track resolution status in real-time.",
            timestamp = System.currentTimeMillis() - 86400000L * 4,
            isRead = true,
            complaintId = null
        )
    )

    fun getAllComplaints(): List<Complaint> {
        return complaints.sortedByDescending { it.createdAt }
    }

    fun getRecentComplaints(limit: Int = 3): List<Complaint> {
        return getAllComplaints().take(limit)
    }

    fun getComplaintById(complaintId: String): Complaint? {
        return complaints.find { it.complaintId.equals(complaintId.trim(), ignoreCase = true) }
    }

    fun addComplaint(complaint: Complaint) {
        complaints.add(0, complaint)
        // Auto-generate a submission notification
        addNotification(
            NotificationItem(
                id = "NOTIF-${System.currentTimeMillis()}",
                title = "Complaint Submitted (${complaint.complaintId})",
                message = "Your report '${complaint.title}' has been registered and marked as Pending.",
                timestamp = System.currentTimeMillis(),
                isRead = false,
                complaintId = complaint.complaintId
            )
        )
    }

    fun updateComplaintStatus(complaintId: String, newStatus: String): Boolean {
        val index = complaints.indexOfFirst { it.complaintId.equals(complaintId.trim(), ignoreCase = true) }
        if (index >= 0) {
            val oldComplaint = complaints[index]
            val updated = oldComplaint.copy(
                status = newStatus,
                updatedAt = System.currentTimeMillis()
            )
            complaints[index] = updated

            // Generate notification for the simulated status update
            addNotification(
                NotificationItem(
                    id = "NOTIF-${System.currentTimeMillis()}",
                    title = "Status Update: $newStatus (${complaintId})",
                    message = "Complaint '${oldComplaint.title}' is now marked as $newStatus.",
                    timestamp = System.currentTimeMillis(),
                    isRead = false,
                    complaintId = complaintId
                )
            )
            return true
        }
        return false
    }

    /**
     * Cycles status: Pending -> In Progress -> Resolved -> Pending
     * Enables quick one-tap simulation in the UI.
     */
    fun simulateNextStatus(complaintId: String): Complaint? {
        val complaint = getComplaintById(complaintId) ?: return null
        val nextStatus = when (complaint.status) {
            Complaint.STATUS_PENDING -> Complaint.STATUS_IN_PROGRESS
            Complaint.STATUS_IN_PROGRESS -> Complaint.STATUS_RESOLVED
            else -> Complaint.STATUS_PENDING
        }
        updateComplaintStatus(complaintId, nextStatus)
        return getComplaintById(complaintId)
    }

    fun searchAndFilterComplaints(
        query: String,
        statusFilter: String = "All",
        categoryFilter: String = "All"
    ): List<Complaint> {
        return complaints.filter { complaint ->
            val matchesStatus = if (statusFilter == "All" || statusFilter.isBlank()) {
                true
            } else {
                complaint.status.equals(statusFilter, ignoreCase = true)
            }

            val matchesCategory = if (categoryFilter == "All" || categoryFilter.isBlank()) {
                true
            } else {
                complaint.category.contains(categoryFilter, ignoreCase = true)
            }

            val matchesQuery = if (query.isBlank()) {
                true
            } else {
                complaint.title.contains(query, ignoreCase = true) ||
                        complaint.complaintId.contains(query, ignoreCase = true) ||
                        complaint.category.contains(query, ignoreCase = true) ||
                        complaint.location.contains(query, ignoreCase = true) ||
                        complaint.description.contains(query, ignoreCase = true)
            }

            matchesStatus && matchesCategory && matchesQuery
        }.sortedByDescending { it.createdAt }
    }

    // Notifications
    fun getNotifications(): List<NotificationItem> {
        return notifications.sortedByDescending { it.timestamp }
    }

    fun addNotification(notification: NotificationItem) {
        notifications.add(0, notification)
    }

    fun markAllNotificationsRead() {
        notifications.forEach { it.isRead = true }
    }

    fun getUnreadNotificationCount(): Int {
        return notifications.count { !it.isRead }
    }

    // Counts for dashboard
    fun getTotalCount(): Int = complaints.size

    fun getPendingCount(): Int = complaints.count { it.status == Complaint.STATUS_PENDING }

    fun getInProgressCount(): Int = complaints.count { it.status == Complaint.STATUS_IN_PROGRESS }

    fun getResolvedCount(): Int = complaints.count { it.status == Complaint.STATUS_RESOLVED }
}
