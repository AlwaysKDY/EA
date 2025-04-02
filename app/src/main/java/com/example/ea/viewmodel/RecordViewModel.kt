package com.example.ea.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.model.DataPointEntity
import com.example.ea.model.RecordEntity
import com.example.ea.repository.RecordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecordViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecordRepository(application)

    private val _recordList = MutableStateFlow<List<RecordEntity>>(emptyList())
    val recordList: StateFlow<List<RecordEntity>> = _recordList

    private val _currentPoints = MutableStateFlow<List<DataPointEntity>>(emptyList())
    val currentPoints: StateFlow<List<DataPointEntity>> = _currentPoints

    private val _diagnosis = MutableStateFlow<String?>(null)
    val diagnosis: StateFlow<String?> = _diagnosis

    init {
        viewModelScope.launch {
            try {
                if (repository.getAllRecords().isEmpty()) {
                    val now = System.currentTimeMillis()
                    val fakeRecords = listOf(
                        RecordEntity(
                            userId = 1,
                            deviceName = "Device A",
                            timestamp = now,
                            mode = "定时",
                            duration = 60,
                            interval = 10,
                            diagnosis = null
                        ),
                        RecordEntity(
                            userId = 1,
                            deviceName = "Device B",
                            timestamp = now - 100_000,
                            mode = "连续",
                            duration = 120,
                            interval = null,
                            diagnosis = null
                        )
                    )

                    for (record in fakeRecords) {
                        val id = repository.insertOnlyRecord(record)
                        val points = List(6) { i ->
                            DataPointEntity(
                                recordId = id,
                                timestamp = now + i * 10_000L,
                                na = (130 + i).toFloat(),
                                k = 3.5f + i * 0.1f,
                                ca = 2.0f + i * 0.05f,
                                ph = 9.0f + (i - 3) * 0.1f
                            )
                        }
                        repository.insertOnlyPoints(points)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            loadRecords()
        }
    }

    fun loadRecords() {
        viewModelScope.launch {
            _recordList.value = repository.getAllRecords()
        }
    }

    fun loadPointsForRecord(recordId: Long) {
        viewModelScope.launch {
            _currentPoints.value = repository.getDataPoints(recordId)
        }
    }

    fun saveRecord(record: RecordEntity, points: List<DataPointEntity>) {
        viewModelScope.launch {
            repository.insertRecordWithPoints(record, points)
            loadRecords()
        }
    }

    fun deleteRecord(recordId: Long) {
        viewModelScope.launch {
            repository.deleteRecordAndPoints(recordId)
            loadRecords()
        }
    }

    fun diagnoseRecord(recordId: Long) {
        viewModelScope.launch {
            val points = repository.getDataPoints(recordId)
            if (points.isNotEmpty()) {
                val avgPh = points.map { it.ph }.average()
                _diagnosis.value = when {
                    avgPh < 6.8 -> "⚠️ 警告：pH 偏低，可能存在酸中毒风险"
                    avgPh > 7.8 -> "⚠️ 警告：pH 偏高，可能存在碱中毒风险"
                    else -> "✅ 检测正常，建议继续监测"
                }
            } else {
                _diagnosis.value = "⚠️ 无数据可诊断"
            }
        }
    }
}
