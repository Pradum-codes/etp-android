package com.pradumcodes.practical.apps.u2.repository.data.repository

import com.pradumcodes.practical.apps.u2.repository.data.model.User

interface UserRepository {

    suspend fun getUsers(): List<User>

    suspend fun getUserById(id: Int): User?
}