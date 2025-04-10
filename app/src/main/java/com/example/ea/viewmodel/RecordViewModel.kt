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
import com.example.ea.util.insertMockContinuousRecord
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
    var currentUserRole: String = "user" // or "doctor"

    val comments = MutableStateFlow<List<ConsultComment>>(emptyList())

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

    fun insertMockData() {
        viewModelScope.launch {
            insertMockContinuousRecord(
                recordDao = db.recordDao(),
                dataPointDao = db.dataPointDao(),
                userId = 1,                  // ✅ 默认用户 ID
                petId = 1,                  // ✅ 默认宠物 ID
                deviceName = "BLE-TEST",   // ✅ 默认设备名
                durationSeconds = 3600,     // ✅ 1小时
                samplingIntervalSeconds = 60
            )
        }
    }
}
