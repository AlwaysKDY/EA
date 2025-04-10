package com.example.ea.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "records")
data class RecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Int,
    val deviceName: String,
    val timestamp: Long,
    val mode: String,       // "定时"/"连续"
    val duration: Int,      // 检测时长（秒）
    val interval: Int?,     // 定时间隔，仅定时检测使用
    val diagnosis: String?,  // 可空，AI 诊断

    val petId: Int? = null,
    val isConsulted: Boolean = false

)
