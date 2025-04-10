package com.example.ea.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ea.model.DataPointEntity

@Dao
interface DataPointDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(dataPoint: DataPointEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dataPoints: List<DataPointEntity>)

    @Query("SELECT * FROM record_data_point WHERE recordId = :recordId ORDER BY timestamp ASC")
    suspend fun getByRecordId(recordId: Long): List<DataPointEntity>

    @Query("DELETE FROM record_data_point WHERE recordId = :recordId")
    suspend fun deleteByRecordId(recordId: Long)
}

