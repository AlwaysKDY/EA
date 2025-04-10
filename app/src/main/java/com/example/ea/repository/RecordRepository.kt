package com.example.ea.repository

import android.content.Context
import com.example.ea.database.AppDatabase
import com.example.ea.model.DataPointEntity
import com.example.ea.model.RecordEntity
import com.example.ea.model.RecordWithUserAndPet

class RecordRepository(context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val recordDao = db.recordDao()
    private val dataPointDao = db.dataPointDao()

    suspend fun getDataPoints(recordId: Long): List<DataPointEntity> {
        return dataPointDao.getByRecordId(recordId)
    }

    suspend fun insertOnlyRecord(record: RecordEntity): Long {
        return recordDao.insert(record)
    }

    suspend fun insertOnlyPoints(points: List<DataPointEntity>) {
        dataPointDao.insertAll(points)
    }

    // ✅ 新增：用户视角（显示 pet 名）
    suspend fun getUserRecordsWithPet(userId: Int): List<RecordWithUserAndPet> {
        return recordDao.getUserRecordsWithPet(userId)
    }

    // ✅ 新增：医生视角（查看所有问诊记录）
    suspend fun getConsultedRecordsWithUserAndPet(): List<RecordWithUserAndPet> {
        return recordDao.getConsultedRecordsWithUserAndPet()
    }

    // ✅ 新增：更新问诊状态
    suspend fun updateConsultStatus(recordId: Long, status: Boolean) {
        return recordDao.updateConsultStatus(recordId, status)
    }
}
