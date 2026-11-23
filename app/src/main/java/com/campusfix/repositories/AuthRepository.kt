package com.campusfix.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

/**
 * Repository handling Firebase Authentication operations.
 *
 * TODO: Implement login, registration, and sign-out logic.
 */
class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    /** Returns the currently signed-in user, or null. */
    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    /** Returns true if a user is currently signed in. */
    fun isLoggedIn(): Boolean = auth.currentUser != null

    /** Signs out the current user. */
    fun signOut() {
        auth.signOut()
    }
}
