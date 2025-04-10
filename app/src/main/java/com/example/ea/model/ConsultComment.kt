package com.example.ea.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "consult_comment",
    foreignKeys = [
        ForeignKey(
            entity = RecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["recordId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["doctorId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ConsultComment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val recordId: Long,
    val doctorId: Int,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
