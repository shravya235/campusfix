package com.campusfix.repositories

import com.campusfix.models.User
import com.campusfix.utils.MockDataStore

/**
 * Repository handling Authentication operations.
 *
 * Currently operates in mock mode using [MockDataStore].
 * Modularized so Firebase Authentication can be plugged in seamlessly.
 */
class AuthRepository {

    /** Returns the currently signed-in user, or null if logged out. */
    fun getCurrentUser(): User? = if (MockDataStore.isLoggedIn) MockDataStore.currentUser else null

    /** Returns true if a user is currently signed in. */
    fun isLoggedIn(): Boolean = MockDataStore.isLoggedIn

    /** Signs in with email, password, and role. */
    fun login(email: String, role: String): Result<User> {
        val foundUser = MockDataStore.findUserByEmail(email, role)
        val userToLogin = if (foundUser != null) {
            foundUser
        } else {
            // Allow general login for mock testing if valid format
            val defaultName = email.substringBefore("@").replace(".", " ").split(" ")
                .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
            val newUser = User(
                uid = if (role == "admin") "ADM-2001" else "NNM23CB053",
                name = defaultName.ifBlank { if (role == "admin") "Campus Admin" else "Alex Smith" },
                email = email,
                role = role
            )
            MockDataStore.registerUser(newUser)
            newUser
        }
        MockDataStore.currentUser = userToLogin
        MockDataStore.isLoggedIn = true
        return Result.success(userToLogin)
    }

    /** Registers a new student user. */
    fun register(user: User): Result<User> {
        MockDataStore.registerUser(user)
        return Result.success(user)
    }

    /** Signs out the current user. */
    fun signOut() {
        MockDataStore.isLoggedIn = false
    }
}
