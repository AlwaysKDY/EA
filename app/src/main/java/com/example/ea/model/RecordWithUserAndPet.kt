package com.example.ea.model

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class RecordWithUserAndPet(
    @Embedded val record: RecordEntity,

    @ColumnInfo(name = "userName")
    val userName: String?,

    @ColumnInfo(name = "petName")
    val petName: String?
)
