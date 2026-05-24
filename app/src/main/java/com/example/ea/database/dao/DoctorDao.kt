package com.example.ea.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ea.model.Doctor

@Dao
interface DoctorDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(doctors: List<Doctor>)

    @Query("SELECT * FROM doctor ORDER BY recentPatients DESC")
    suspend fun getAllDoctors(): List<Doctor>

    @Query("SELECT * FROM doctor WHERE id = :id")
    suspend fun getDoctorById(id: Int): Doctor?

    @Query("SELECT COUNT(*) FROM doctor")
    suspend fun getCount(): Int
}
