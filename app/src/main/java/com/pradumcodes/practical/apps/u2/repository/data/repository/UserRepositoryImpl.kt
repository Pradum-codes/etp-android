package com.pradumcodes.practical.apps.u2.repository.data.repository

import com.pradumcodes.practical.apps.u2.repository.data.model.User
import kotlinx.coroutines.delay

class UserRepositoryImpl : UserRepository {

    private val users = listOf(
        User(1, "Aman", "aman@example.com"),
        User(2, "Rahul", "rahul@example.com"),
        User(3, "Priya", "priya@example.com")
    )

    override suspend fun getUsers(): List<User> {
        delay(1000)
        return users
    }

    override suspend fun getUserById(id: Int): User? {
        return users.find { it.id == id }
    }
}