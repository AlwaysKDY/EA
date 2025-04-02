package com.example.ea.repository

import android.content.Context
import com.example.ea.database.AppDatabase
import com.example.ea.model.User

class UserRepository(context: Context) {
    private val userDao = AppDatabase.getInstance(context).userDao()

    suspend fun register(username: String, password: String): Boolean {
        val exist = userDao.getUserByUsername(username)
        return if (exist == null) {
            userDao.insert(User(username = username, password = password))
            true
        } else {
            false
        }
    }

    suspend fun login(username: String, password: String): Boolean {
        val user = userDao.getUserByUsername(username)
        return user != null && user.password == password
    }
}
