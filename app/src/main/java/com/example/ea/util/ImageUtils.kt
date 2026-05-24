package com.example.ea.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * 将选择的图片复制到应用内部存储，返回持久化的URI字符串
 */
fun copyImageToInternalStorage(context: Context, sourceUri: Uri, subfolder: String = "avatars"): String? {
    return try {
        val dir = File(context.filesDir, subfolder)
        if (!dir.exists()) dir.mkdirs()
        val fileName = "${UUID.randomUUID()}.jpg"
        val destFile = File(dir, fileName)
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        }
        destFile.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
