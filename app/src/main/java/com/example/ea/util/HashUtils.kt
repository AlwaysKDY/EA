package com.example.ea.util

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

object HashUtils {

    // 生成 Base64 编码的盐
    fun generateSalt(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    // 对密码+盐进行 SHA-256 加密，结果同样用 Base64 编码
    fun hashPassword(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val input = (salt + password).toByteArray()
        val hash = md.digest(input)
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }
}
