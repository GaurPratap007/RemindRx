package com.example.remindrx.data.repository

import com.example.remindrx.data.dao.UserDao
import com.example.remindrx.data.model.User
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    fun getUser(userId: String = "PRIMARY_USER"): Flow<User?> = userDao.getUser(userId)

    suspend fun getUserSync(userId: String = "PRIMARY_USER"): User? = userDao.getUserSync(userId)

    suspend fun insertOrUpdateUser(user: User) {
        val existing = userDao.getUserSync(user.userId)
        if (existing == null) {
            userDao.insertUser(user)
        } else {
            userDao.updateUser(user)
        }
    }
}

