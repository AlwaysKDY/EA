package com.example.ea.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.ea.model.RecordEntity
import com.example.ea.model.RecordWithUserAndPet

@Dao
interface RecordDao {

    @Insert
    suspend fun insert(record: RecordEntity): Long

    @Query("DELETE FROM records WHERE id = :recordId")
    suspend fun deleteById(recordId: Long)

    @Update
    suspend fun update(record: RecordEntity)

    @Query("SELECT * FROM records")
    suspend fun getAll(): List<RecordEntity>

    @Query("SELECT * FROM records WHERE id = :recordId")
    suspend fun getById(recordId: Long): RecordEntity?

    @Query("""
    SELECT r.*, u.username AS userName, p.name AS petName
    FROM records r
    LEFT JOIN user u ON r.userId = u.id
    LEFT JOIN pet p ON r.petId = p.id
    WHERE r.userId = :userId
""")
    suspend fun getUserRecordsWithPet(userId: Int): List<RecordWithUserAndPet>

    @Query("""
    SELECT r.*, u.username AS userName, p.name AS petName
    FROM records r
    LEFT JOIN user u ON r.userId = u.id
    LEFT JOIN pet p ON r.petId = p.id
    WHERE r.isConsulted = 1
""")
    suspend fun getConsultedRecordsWithUserAndPet(): List<RecordWithUserAndPet>

    @Query("UPDATE records SET isConsulted = :status WHERE id = :recordId")
    suspend fun updateConsultStatus(recordId: Long, status: Boolean)

}
