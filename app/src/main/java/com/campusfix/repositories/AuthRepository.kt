package com.campusfix.repositories

import com.campusfix.models.User
import com.campusfix.network.CampusNetwork
import com.campusfix.network.LoginRequest
import com.campusfix.network.RegistrationRequest
import com.campusfix.network.Session

class AuthRepository {
    fun getCurrentUser(): User? = Session.current?.user

    suspend fun login(email: String, password: String, expectedRole: String): User {
        val session = CampusNetwork.api.login(LoginRequest(email, password))
        require(session.user.role == expectedRole || session.user.role == com.campusfix.utils.Constants.ROLE_ADMIN) {
            "Select the role assigned to this account."
        }
        Session.current = session
        return session.user
    }

    suspend fun register(name: String, email: String, studentNumber: String, password: String): User {
        val session = CampusNetwork.api.register(RegistrationRequest(name, email, studentNumber, password))
        Session.current = session
        return session.user
    }

    fun signOut() {
        Session.current = null
    }
}
