package com.example.ea.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ea.model.ConsultComment

@Dao
interface ConsultCommentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: ConsultComment): Long

    @Query("SELECT * FROM consult_comment WHERE recordId = :recordId ORDER BY timestamp ASC")
    suspend fun getCommentsByRecord(recordId: Long): List<ConsultComment>

    @Query("SELECT * FROM consult_comment WHERE doctorId = :doctorId ORDER BY timestamp DESC")
    suspend fun getCommentsByDoctor(doctorId: Int): List<ConsultComment>
}
