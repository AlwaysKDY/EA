package com.example.ea.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val password: String,       // 加密后的密码
    val salt: String,           // 加密用的盐
    val email: String,          // 注册邮箱
    val createdAt: Long = System.currentTimeMillis(),
    val role: String = "user", // "user" 或 "doctor"
    val avatarUri: String? = null // 用户头像URI
)

