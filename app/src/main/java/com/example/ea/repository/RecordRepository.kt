package com.example.ea.repository

import android.content.Context
import com.example.ea.database.AppDatabase
import com.example.ea.model.DataPointEntity
import com.example.ea.model.RecordEntity

class RecordRepository(context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val recordDao = db.recordDao()
    private val dataPointDao = db.dataPointDao()

    suspend fun insertRecordWithPoints(record: RecordEntity, points: List<DataPointEntity>) {
        val recordId = recordDao.insert(record)
        val linkedPoints = points.map { it.copy(recordId = recordId) }
        dataPointDao.insertAll(linkedPoints)
    }

    suspend fun getAllRecords(): List<RecordEntity> {
        return recordDao.getAll()
    }

    suspend fun getRecordById(recordId: Long): RecordEntity? {
        return recordDao.getById(recordId)
    }

    suspend fun getDataPoints(recordId: Long): List<DataPointEntity> {
        return dataPointDao.getByRecordId(recordId)
    }

    suspend fun deleteRecordAndPoints(recordId: Long) {
        db.dataPointDao().deleteByRecordId(recordId)
        db.recordDao().deleteById(recordId)
    }

    suspend fun insertOnlyRecord(record: RecordEntity): Long {
        return db.recordDao().insert(record)
    }

    suspend fun insertOnlyPoints(points: List<DataPointEntity>) {
        db.dataPointDao().insertAll(points)
    }

}
