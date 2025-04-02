package com.example.ea.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "record_data_point")
data class DataPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordId: Long,
    val timestamp: Long,
    val na: Float,
    val k: Float,
    val ca: Float,
    val ph: Float
)
