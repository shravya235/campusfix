package com.campusfix.repositories

import com.campusfix.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Repository handling Firestore operations for user profiles.
 *
 * TODO: Implement user profile CRUD operations.
 */
class UserRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection(Constants.COLLECTION_USERS)

    // TODO: Create user profile in Firestore after registration
    // TODO: Get user profile by UID
    // TODO: Update user profile
}
