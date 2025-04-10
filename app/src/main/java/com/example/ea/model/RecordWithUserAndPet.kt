package com.example.ea.model

import androidx.room.Embedded
import androidx.room.ColumnInfo

data class RecordWithUserAndPet(
    @Embedded val record: RecordEntity,

    @ColumnInfo(name = "userName")
    val userName: String?,

    @ColumnInfo(name = "petName")
    val petName: String?
)
