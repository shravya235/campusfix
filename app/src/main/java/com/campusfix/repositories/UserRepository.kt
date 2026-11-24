package com.campusfix.repositories

import com.campusfix.models.User
import com.campusfix.utils.MockDataStore

/**
 * Repository handling user profile operations.
 *
 * Operates in mock mode and provides modular user access.
 */
class UserRepository {

    fun getCurrentUser(): User = MockDataStore.currentUser

    fun getUserById(uid: String): User? = MockDataStore.mockUsers.find { it.uid == uid }

    fun updateUserProfile(user: User) {
        MockDataStore.registerUser(user)
    }
}
