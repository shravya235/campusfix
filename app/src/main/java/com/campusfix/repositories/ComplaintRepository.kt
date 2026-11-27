package com.campusfix.repositories

import com.campusfix.network.CampusNetwork
import com.campusfix.network.ComplaintRequest
import com.campusfix.network.StatusRequest

class ComplaintRepository(admin: Boolean = false) {
    private val scope = if (admin) "admin" else "student"
    private val api get() = CampusNetwork.api

    suspend fun dashboard() = api.dashboard(scope)

    suspend fun list(page: Int, query: String? = null, status: String? = null, category: String? = null) =
        api.complaints(scope, page, query, status, category)

    suspend fun detail(id: String) = api.complaint(scope, id)

    suspend fun image(id: String): ByteArray = api.image(scope, id).use { it.bytes() }

    suspend fun submit(request: ComplaintRequest) = api.submit(request)

    suspend fun categories() = api.categories()

    suspend fun updateStatus(id: String, status: String) = api.changeStatus(id, StatusRequest(status))
}
