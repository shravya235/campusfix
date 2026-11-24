package com.campusfix.repositories

import com.campusfix.models.Complaint
import com.campusfix.utils.MockDataStore

/**
 * Repository handling operations for complaints.
 *
 * Operates in in-memory mock mode. Architecture is decoupled so Firestore
 * operations can replace or back these methods when connected to backend.
 */
class ComplaintRepository {

    fun getAllComplaints(): List<Complaint> = MockDataStore.getAllComplaints()

    fun getRecentComplaints(limit: Int = 3): List<Complaint> = MockDataStore.getRecentComplaints(limit)

    fun getComplaintById(id: String): Complaint? = MockDataStore.getComplaintById(id)

    fun addComplaint(complaint: Complaint) {
        MockDataStore.addComplaint(complaint)
    }

    fun updateComplaintStatus(complaintId: String, newStatus: String): Boolean {
        return MockDataStore.updateComplaintStatus(complaintId, newStatus)
    }

    fun simulateNextStatus(complaintId: String): Complaint? {
        return MockDataStore.simulateNextStatus(complaintId)
    }

    fun searchAndFilterComplaints(
        query: String,
        statusFilter: String = "All",
        categoryFilter: String = "All"
    ): List<Complaint> {
        return MockDataStore.searchAndFilterComplaints(query, statusFilter, categoryFilter)
    }

    fun getStats(): Map<String, Int> {
        return mapOf(
            "total" to MockDataStore.getTotalCount(),
            "pending" to MockDataStore.getPendingCount(),
            "inProgress" to MockDataStore.getInProgressCount(),
            "resolved" to MockDataStore.getResolvedCount()
        )
    }
}
