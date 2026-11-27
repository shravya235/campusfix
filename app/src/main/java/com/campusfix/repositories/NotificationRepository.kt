package com.campusfix.repositories

import com.campusfix.network.CampusNetwork

class NotificationRepository {
    suspend fun list(page: Int = 1, limit: Int? = null) = CampusNetwork.api.notifications(page, limit)

    suspend fun markRead(id: String) = CampusNetwork.api.markRead(id)
}
