package com.campusfix.models

/**
 * Represents a user in the Campus Fix system.
 *
 * @property uid Firebase Authentication UID.
 * @property name Full name of the user.
 * @property email Email address.
 * @property role Either "student" or "admin".
 * @property createdAt Timestamp of account creation (epoch millis).
 */
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
