package com.campusfix.models

/**
 * Represents a user in the Campus Fix system.
 *
 * @property uid Unique account identifier from MongoDB.
 * @property name Full name of the user.
 * @property email Email address.
 * @property role Either "student" or "admin".
 * @property department Academic department or office.
 * @property createdAt Timestamp of account creation (epoch millis).
 */
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val department: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val studentNumber: String? = null
)

