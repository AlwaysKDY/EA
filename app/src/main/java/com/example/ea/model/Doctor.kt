package com.example.ea.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "doctor")
data class Doctor(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val gender: String,           // "男" 或 "女"
    val avatarResIndex: Int,      // 系统头像索引
    val phone: String,            // 联系方式
    val hospital: String,         // 所属医院
    val specialty: String,        // 擅长专业
    val workTime: String,         // 工作时间
    val recentPatients: Int,      // 近期接诊量
    val experience: Int,          // 从业年限
    val rating: Float,            // 评分 (1-5)
    val introduction: String      // 个人简介
)
