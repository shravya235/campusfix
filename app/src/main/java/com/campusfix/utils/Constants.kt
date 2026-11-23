package com.campusfix.utils

/**
 * Application-wide constants for Firestore collection names, roles, and categories.
 */
object Constants {

    // Firestore collections
    const val COLLECTION_USERS = "users"
    const val COLLECTION_COMPLAINTS = "complaints"

    // User roles
    const val ROLE_STUDENT = "student"
    const val ROLE_ADMIN = "admin"

    // Complaint categories
    val CATEGORIES = listOf(
        "Broken Classroom Furniture",
        "Faulty Projector",
        "Electrical Problem",
        "Water Leakage",
        "Washroom Maintenance",
        "Other"
    )

    // Firebase Storage paths
    const val STORAGE_COMPLAINT_IMAGES = "complaint_images"
}
