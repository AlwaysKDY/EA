package com.example.ea.util

import com.example.ea.database.dao.DataPointDao
import com.example.ea.database.dao.RecordDao
import com.example.ea.model.DataPointEntity
import com.example.ea.model.RecordEntity

suspend fun insertMockContinuousRecord(
    recordDao: RecordDao,
    dataPointDao: DataPointDao,
    userId: Int = 1,
    petId: Int? = 1,
    deviceName: String = "模拟设备",
    durationSeconds: Int = 1800,
    samplingIntervalSeconds: Int = 60,
    startTimestamp: Long = System.currentTimeMillis()
) {
    val record = RecordEntity(
        userId = userId,
        petId = petId,
        deviceName = deviceName,
        timestamp = startTimestamp,
        mode = "连续",
        duration = durationSeconds,
        interval = null,
        diagnosis = null
    )
    val recordId = recordDao.insert(record)

    val numPoints = durationSeconds / samplingIntervalSeconds
    val points = (0 until numPoints).map { i ->
        val t = startTimestamp + i * samplingIntervalSeconds * 1000L
        DataPointEntity(
            recordId = recordId,
            timestamp = t,
            na = (135..145).random() + (0..9).random() / 10f,
            k = (3..6).random() + (0..9).random() / 10f,
            ca = (2..3).random() + (0..9).random() / 10f,
            ph = (720..745).random() / 100f
        )
    }

    dataPointDao.insertAll(points)
}
