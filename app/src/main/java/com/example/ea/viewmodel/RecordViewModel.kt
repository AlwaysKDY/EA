package com.example.ea.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.database.AppDatabase
import com.example.ea.model.ConsultComment
import com.example.ea.model.DataPointEntity
import com.example.ea.model.RecordEntity
import com.example.ea.model.RecordWithUserAndPet
import com.example.ea.repository.RecordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecordViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = RecordRepository(application)

    private val _recordList = MutableStateFlow<List<RecordWithUserAndPet>>(emptyList())
    val recordList: StateFlow<List<RecordWithUserAndPet>> = _recordList

    private val _currentPoints = MutableStateFlow<List<DataPointEntity>>(emptyList())
    val currentPoints: StateFlow<List<DataPointEntity>> = _currentPoints

    private val _diagnosis = MutableStateFlow<String?>(null)
    val diagnosis: StateFlow<String?> = _diagnosis

    var currentUserId: Int = -1
    var currentUserRole: String = "user"

    val comments = MutableStateFlow<List<ConsultComment>>(emptyList())

    private var sampleInserted = false

    fun loadConsultComments(recordId: Long) {
        viewModelScope.launch {
            comments.value = AppDatabase.getInstance(getApplication())
                .consultCommentDao().getCommentsByRecord(recordId)
        }
    }

    fun submitConsultComment(recordId: Long, doctorId: Int, content: String) {
        viewModelScope.launch {
            val comment = ConsultComment(
                recordId = recordId,
                doctorId = doctorId,
                content = content
            )
            AppDatabase.getInstance(getApplication())
                .consultCommentDao().insertComment(comment)
            loadConsultComments(recordId) // 刷新
        }
    }

    fun loadRecords() {
        viewModelScope.launch {
            // 插入样例数据（仅一次，currentUserId != -1 表示已设置）
            if (!sampleInserted && currentUserId != -1) {
                val existing = repository.getUserRecordsWithPet(currentUserId)
                if (existing.isEmpty()) {
                    insertSampleRecords()
                }
                sampleInserted = true
            }

            val records = when (currentUserRole) {
                "doctor" -> {
                    val own = repository.getUserRecordsWithPet(currentUserId)
                    val consulted = repository.getConsultedRecordsWithUserAndPet()
                    (own + consulted).distinctBy { it.record.id }
                }
                else -> repository.getUserRecordsWithPet(currentUserId)
            }
            _recordList.value = records
        }
    }

    private suspend fun insertSampleRecords() {
        val now = System.currentTimeMillis()
        val samples = listOf(
            RecordEntity(
                userId = currentUserId,
                deviceName = "EA-Monitor-01",
                timestamp = now - 86400000L * 2, // 2天前
                mode = "定时",
                duration = 21600,
                interval = 60,
                diagnosis = "✅ 检测正常，建议继续监测",
                petId = null
            ),
            RecordEntity(
                userId = currentUserId,
                deviceName = "EA-Monitor-01",
                timestamp = now - 86400000L, // 1天前
                mode = "连续",
                duration = 1800,
                interval = null,
                diagnosis = "⚠️ 警告：pH 偏低，可能存在酸中毒风险",
                petId = null
            ),
            RecordEntity(
                userId = currentUserId,
                deviceName = "EA-Sensor-02",
                timestamp = now - 3600000L * 6, // 6小时前
                mode = "定时",
                duration = 43200,
                interval = 300,
                diagnosis = "✅ 检测正常，建议继续监测",
                petId = null
            )
        )

        for (record in samples) {
            val recordId = repository.insertOnlyRecord(record)
            // 为每条记录插入几个数据点
            val baseTime = record.timestamp
            val points = (1..5).map { i ->
                DataPointEntity(
                    recordId = recordId,
                    timestamp = baseTime + i * 60000L,
                    na = 135f + (Math.random() * 10).toFloat(),
                    k = 3.5f + (Math.random() * 1.5).toFloat(),
                    ca = 2.1f + (Math.random() * 0.5).toFloat(),
                    ph = if (record.diagnosis?.contains("偏低") == true) 6.5f + (Math.random() * 0.3).toFloat()
                         else 7.2f + (Math.random() * 0.4).toFloat()
                )
            }
            repository.insertOnlyPoints(points)
        }
    }

    fun toggleConsultStatus(recordId: Long, newState: Boolean) {
        viewModelScope.launch {
            repository.updateConsultStatus(recordId, newState)
            loadRecords()
        }
    }

    fun loadPointsForRecord(recordId: Long) {
        viewModelScope.launch {
            _currentPoints.value = repository.getDataPoints(recordId)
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
