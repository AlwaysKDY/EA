package com.example.ea.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "pet_photo",
    foreignKeys = [
        ForeignKey(
            entity = Pet::class,
            parentColumns = ["id"],
            childColumns = ["petId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PetPhoto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val petId: Int,
    val uri: String,
    val category: String, // "daily" 或 "medical"
    val timestamp: Long = System.currentTimeMillis(),
    val description: String? = null
)
