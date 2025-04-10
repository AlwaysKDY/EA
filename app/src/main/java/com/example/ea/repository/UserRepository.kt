package com.example.ea.repository

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.ea.database.AppDatabase
import com.example.ea.model.User
import com.example.ea.util.HashUtils

class UserRepository(context: Context) {
    private val userDao = AppDatabase.getInstance(context).userDao()

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun register(username: String, rawPassword: String, email: String, role: String): Boolean {
        val exist = userDao.getUserByUsername(username)
        if (exist != null) return false

        val salt = HashUtils.generateSalt()
        val encrypted = HashUtils.hashPassword(rawPassword, salt)
        val user = User(username = username, password = encrypted, salt = salt, email = email, role = role)
        userDao.insert(user)
        return true
    }

    sealed class LoginResult {
        object Success : LoginResult()
        object UserNotFound : LoginResult()
        object WrongPassword : LoginResult()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun login(username: String, password: String): LoginResult {
        val user = userDao.getUserByUsername(username) ?: return LoginResult.UserNotFound
        val hash = HashUtils.hashPassword(password, user.salt)
        return if (user.password == hash) LoginResult.Success else LoginResult.WrongPassword
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun resetPassword(username: String, newPassword: String): Boolean {
        val user = userDao.getUserByUsername(username) ?: return false
        val salt = HashUtils.generateSalt()
        val hash = HashUtils.hashPassword(newPassword, salt)
        val updated = user.copy(password = hash, salt = salt)
        userDao.update(updated)
        return true
    }

    suspend fun findUser(username: String): User? {
        return userDao.getUserByUsername(username)
    }

}
