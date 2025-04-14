package com.example.ea.viewmodel

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.bluetooth.BluetoothManager
import com.example.ea.bluetooth.CommandBuilder
import com.example.ea.datastore.AppPreferences
import com.example.ea.model.DataPointEntity
import com.example.ea.model.RecordEntity
import com.example.ea.repository.DeviceRepository
import com.example.ea.repository.RecordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.random.Random

@RequiresApi(Build.VERSION_CODES.S)
class DeviceViewModel(application: Application) : AndroidViewModel(application) {

    private val deviceRepository = DeviceRepository(application)
    private val recordRepository = RecordRepository(application)

    private val _deviceList = MutableStateFlow<List<String>>(emptyList())
    val deviceList: StateFlow<List<String>> = _deviceList

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected

    private val _currentDevice = MutableStateFlow<String?>(null)
    val currentDevice: StateFlow<String?> = _currentDevice

    private val _isConnecting = MutableStateFlow(false)
    val isConnecting: StateFlow<Boolean> = _isConnecting

    private val _isDetecting = MutableStateFlow(false)
    val isDetecting: StateFlow<Boolean> = _isDetecting

    private val _activeRecord = MutableStateFlow<RecordEntity?>(null)
    val activeRecord: StateFlow<RecordEntity?> = _activeRecord

    private var activeRecordId: Long = -1L
    private var listeningJob: Job? = null

    private lateinit var prefs: AppPreferences

    init {
        viewModelScope.launch {
            prefs = AppPreferences(getApplication())
            prefs.lastDevice.collect { last ->
                if (!last.isNullOrBlank() && !_isConnected.value) {
                    connectToDevice(last, application)
                }
            }
        }
    }

    private val bluetoothManager = BluetoothManager(application.applicationContext)

    fun setBluetoothMode(mode: BluetoothManager.BluetoothMode) {
        bluetoothManager.setMode(mode)
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun scanDevices(context: android.content.Context) {
        viewModelScope.launch {
            deviceRepository.getDevices().collect { devices ->
                _deviceList.value = devices
                if (devices.isEmpty()) {
                    android.widget.Toast.makeText(context, "未发现可用蓝牙设备", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun connectToDevice(deviceName: String, context: android.content.Context) {
        viewModelScope.launch {
            _isConnecting.value = true
            val success = withContext(Dispatchers.IO) {
                deviceRepository.connectToDevice(deviceName)
            }
            _isConnecting.value = false

            if (success) {
                _isConnected.value = true
                _currentDevice.value = deviceName
                prefs.setLastDevice(deviceName)
                android.widget.Toast.makeText(context, "连接成功：$deviceName", android.widget.Toast.LENGTH_SHORT).show()
            } else {
                _isConnected.value = false
                _currentDevice.value = null
                android.widget.Toast.makeText(context, "❌ 连接失败，请检查设备", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun startNewRecord(
        userId: Int,
        petId: Int?,
        deviceName: String,
        mode: String,
        duration: Int,
        interval: Int?
    ): Long {
        val record = RecordEntity(
            userId = userId,
            petId = petId,
            deviceName = deviceName,
            timestamp = System.currentTimeMillis(),
            mode = mode,
            duration = duration,
            interval = interval,
            diagnosis = null
        )
        val recordId = recordRepository.insertOnlyRecord(record)
        _activeRecord.value = record.copy(id = recordId)
        activeRecordId = recordId
        return recordId
    }

    @androidx.annotation.RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
    fun sendTimedDetection(userId: Int, petId: Int?, intervalSeconds: Int, durationSeconds: Int) {
        viewModelScope.launch  {
            val recordId = startNewRecord(
                userId = userId,
                petId = petId,
                deviceName = currentDevice.value ?: "未知设备",
                mode = "定时",
                duration = durationSeconds,
                interval = intervalSeconds
            )
            val cmd = CommandBuilder.build(0x01, intervalSeconds.toByte(), durationSeconds.toByte())
            if (deviceRepository.sendCommand(cmd)) {
                _isDetecting.value = true
                startListeningForData(recordId)
            }
        }
    }

    @androidx.annotation.RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
    fun sendContinuousDetection(userId: Int, petId: Int?, durationSeconds: Int) {
        viewModelScope.launch {
            val recordId = startNewRecord(
                userId = userId,
                petId = petId,
                deviceName = currentDevice.value ?: "未知设备",
                mode = "连续",
                duration = durationSeconds,
                interval = null
            )
            val cmd = CommandBuilder.build(0x02, 0x00, durationSeconds.toByte())
            if (deviceRepository.sendCommand(cmd)) {
                _isDetecting.value = true
                startListeningForData(recordId)
            }
        }
    }

    @androidx.annotation.RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
    fun sendStopCommand() {
        viewModelScope.launch {
            val cmd = CommandBuilder.build(0x03, 0x00, 0x00)
            deviceRepository.sendCommand(cmd)
            _isDetecting.value = false
            stopListening()
        }
    }

    @androidx.annotation.RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
    fun disconnectDevice() {
        deviceRepository.disconnect()
        _isConnected.value = false
        _currentDevice.value = null
        _isConnecting.value = false
        viewModelScope.launch {
            prefs.setLastDevice("")
        }
    }

    private fun startListeningForData(recordId: Long) {
        listeningJob?.cancel()
        listeningJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive && isDetecting.value) {
                val raw = generateFakeData()
                parseRawData(raw, recordId)?.let {
                    recordPoint(it)
                }
                delay(1000L)
            }
        }
    }

    private fun generateFakeData(): ByteArray {
        val buffer = ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putLong(System.currentTimeMillis())
        buffer.putFloat((130..150).random().toFloat())
        buffer.putFloat((3..6).random() + 0.1f)
        buffer.putFloat((1..3).random() + 0.05f)
        buffer.putFloat(Random.nextDouble(6.8, 7.8).toFloat())
        return buffer.array()
    }

    fun stopListening() {
        listeningJob?.cancel()
    }

    private fun parseRawData(raw: ByteArray, recordId: Long): DataPointEntity? {
        return try {
            if (raw.size < 24) return null
            val buffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
            val timestamp = buffer.long
            val na = buffer.float
            val k = buffer.float
            val ca = buffer.float
            val ph = buffer.float
            DataPointEntity(
                recordId = recordId,
                timestamp = timestamp,
                na = na,
                k = k,
                ca = ca,
                ph = ph
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun recordPoint(point: DataPointEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            recordRepository.insertOnlyPoints(listOf(point))
        }
    }
}
