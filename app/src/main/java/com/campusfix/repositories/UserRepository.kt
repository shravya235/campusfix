package com.campusfix.repositories

class UserRepository {
    fun getCurrentUser() = AuthRepository().getCurrentUser()
}
