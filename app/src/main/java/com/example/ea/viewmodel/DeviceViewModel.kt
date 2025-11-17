package com.example.ea.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.bluetooth.BluetoothManager
import com.example.ea.bluetooth.CommandBuilder
import com.example.ea.datastore.AppPreferences
import com.example.ea.model.DataPointEntity
import com.example.ea.model.RecordEntity
import com.example.ea.processing.ProcessedPacket
import com.example.ea.processing.DataProcessor
import com.example.ea.repository.DeviceRepository
import com.example.ea.repository.RecordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import kotlin.random.Random

@RequiresApi(Build.VERSION_CODES.S)
class DeviceViewModel(application: Application) : AndroidViewModel(application) {

    private companion object {
        const val DEBUG_LOG_MAX_SIZE = 50
    }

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
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning
    private val _isDetecting = MutableStateFlow(false)
    val isDetecting: StateFlow<Boolean> = _isDetecting
    private val _activeRecord = MutableStateFlow<RecordEntity?>(null)
    val activeRecord: StateFlow<RecordEntity?> = _activeRecord

    private var activeRecordId: Long = -1L

    // --- 调试模式状态 ---
    private val _isDebugModeEnabled = MutableStateFlow(false)
    val isDebugModeEnabled: StateFlow<Boolean> = _isDebugModeEnabled.asStateFlow()

    private val _latestRawData = MutableStateFlow<List<String>>(emptyList())
    val latestRawData: StateFlow<List<String>> = _latestRawData.asStateFlow()

    private val _latestProcessedData = MutableStateFlow<List<String>>(emptyList())
    val latestProcessedData: StateFlow<List<String>> = _latestProcessedData.asStateFlow()
    // --- 调试模式状态结束 ---

    private lateinit var prefs: AppPreferences

    init {
        viewModelScope.launch {
            prefs = AppPreferences(getApplication())
            prefs.lastDevice.collect { last ->
                if (!last.isNullOrBlank() && !_isConnected.value) {
                    // connectToDevice(last, application)
                }
            }
        }
        setBluetoothMode(BluetoothManager.BluetoothMode.BLE)
        loadBondedDevices()
    }

    fun toggleDebugMode(isEnabled: Boolean) {
        _isDebugModeEnabled.value = isEnabled
        if (!isEnabled) {
            _latestRawData.value = emptyList()
            _latestProcessedData.value = emptyList()
        }
    }


    fun setBluetoothMode(mode: BluetoothManager.BluetoothMode) {
        deviceRepository.setBluetoothMode(mode)
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun loadBondedDevices() {
        viewModelScope.launch {
            deviceRepository.getBondedDevices().collect { devices ->
                _deviceList.value = devices
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun scanForDevices(context: Context) {
        viewModelScope.launch {
            val discoveredDevices = mutableSetOf<String>()

            deviceRepository.scanForDevices()
                .onStart {
                    Log.d("DeviceViewModel", "Scan started")
                    _isScanning.value = true
                    discoveredDevices.clear()
                    _deviceList.value = emptyList() // 清空列表
                }
                .onCompletion {
                    Log.d("DeviceViewModel", "Scan completed")
                    _isScanning.value = false
                    if (discoveredDevices.isEmpty()) {
                        Toast.makeText(context, "未发现新设备", Toast.LENGTH_SHORT).show()
                    }
                }
                .catch { e ->
                    Log.e("DeviceViewModel", "Scan error", e)
                    _isScanning.value = false
                    Toast.makeText(context, "扫描出错: ${e.message}", Toast.LENGTH_SHORT).show()
                }
                .collect { deviceIdentifier ->
                    if (discoveredDevices.add(deviceIdentifier)) {
                        _deviceList.value = discoveredDevices.toList()
                    }
                }
        }
    }


    @RequiresApi(Build.VERSION_CODES.S)
    fun connectToDevice(deviceIdentifier: String, context: android.content.Context) {
        viewModelScope.launch {
            _isConnecting.value = true
            val success = withContext(Dispatchers.IO) {
                deviceRepository.connectToDevice(deviceIdentifier)
            }
            _isConnecting.value = false

            if (success) {
                _isConnected.value = true
                _currentDevice.value = deviceIdentifier.split("|").firstOrNull()
                prefs.setLastDevice(deviceIdentifier)

                setupDataListener()

                android.widget.Toast.makeText(context, "连接成功：${_currentDevice.value}", android.widget.Toast.LENGTH_SHORT).show()
            } else {
                _isConnected.value = false
                _currentDevice.value = null
                android.widget.Toast.makeText(context, "❌ 连接失败，请检查设备", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * ✅ setupDataListener (已重构)
     *
     * 这是修复逻辑错误的版本。
     * 它现在同时处理【原始数据】和【计算后数据】的调试显示。
     */
    private fun setupDataListener() {
        deviceRepository.setDataListener { rawData ->

            // --- 1. 调试逻辑 ---
            // 无论是否在“检测中”，只要开启调试模式就执行
            if (_isDebugModeEnabled.value) {

                // a) 解析数据包
                // 我们在这里解析一次，供两个调试窗口和业务逻辑共同使用
                val processedPacket: ProcessedPacket? = DataProcessor.parsePacket(rawData)

                // b) 填充【原始数据】窗口
                val rawDecimalString = rawData.toDecimalShortsString()
                val newRawList = _latestRawData.value.toMutableList()
                newRawList.add(0, rawDecimalString)
                _latestRawData.value = newRawList.take(DEBUG_LOG_MAX_SIZE)

                // c) 填充【计算后数据】窗口
                val processedLogEntry = processedPacket?.toString() ?: "Invalid Packet: $rawDecimalString"
                val newProcessedList = _latestProcessedData.value.toMutableList()
                newProcessedList.add(0, processedLogEntry)
                _latestProcessedData.value = newProcessedList.take(DEBUG_LOG_MAX_SIZE)
            }

            // --- 2. 业务逻辑 (保存到数据库) ---
            // 仅在“检测中”时执行
            if (_isDetecting.value && activeRecordId != -1L) {
                viewModelScope.launch(Dispatchers.IO) {
                    // ✅ parseRawData 现在只负责转换，不再处理调试
                    parseRawData(rawData, activeRecordId)?.let { dataPoint ->
                        recordPoint(dataPoint)
                    }
                }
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
            activeRecordId = recordId
            val cmd = CommandBuilder.build(0x01, intervalSeconds.toByte(), durationSeconds.toByte())

            if (deviceRepository.sendCommand(cmd)) {
                _isDetecting.value = true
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
            activeRecordId = recordId
            val cmd = CommandBuilder.build(0x02, 0x00, durationSeconds.toByte())
            if (deviceRepository.sendCommand(cmd)) {
                _isDetecting.value = true
            }
        }
    }

    @androidx.annotation.RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
    fun sendStopCommand() {
        viewModelScope.launch {
            val cmd = CommandBuilder.build(0x03, 0x00, 0x00)
            deviceRepository.sendCommand(cmd)
            _isDetecting.value = false
            _activeRecord.value = null
            activeRecordId = -1L
        }
    }

    @androidx.annotation.RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
    fun disconnectDevice() {
        viewModelScope.launch {
            deviceRepository.disconnect()
            _isConnected.value = false
            _currentDevice.value = null
            _isConnecting.value = false
            _isDetecting.value = false
            _activeRecord.value = null
            activeRecordId = -1L
            prefs.setLastDevice("")
        }
    }

    /**
     * ✅ parseRawData (已重构)
     *
     * 此函数的唯一职责是：
     * 1. 解析数据包
     * 2. 验证数据
     * 3. 将其转换为 DataPointEntity 以便存入数据库
     *
     * (所有调试逻辑均已移至 setupDataListener)
     */
    private fun parseRawData(raw: ByteArray, recordId: Long): DataPointEntity? {

        // 1. 将解析和计算任务委托给 DataProcessor
        val processedPacket: ProcessedPacket? = DataProcessor.parsePacket(raw)

        // 2. 检查处理是否成功
        if (processedPacket == null) {
            // Log.w("DeviceViewModel", "DataProcessor 拒绝了无效数据包...") // DataProcessor 内部已有日志
            return null
        }

        // 3. 将处理后的值 (ProcessedPacket) 映射到数据库实体
        try {
            if (processedPacket.na.isNaN() || processedPacket.k.isNaN() ||
                processedPacket.ca.isNaN() || processedPacket.ph.isNaN()) {
                Log.e("DeviceViewModel", "DataProcessor 返回了无效的 NaN 值")
                return null
            }

            return DataPointEntity(
                recordId = recordId,
                timestamp = System.currentTimeMillis(),
                na = processedPacket.na,
                k = processedPacket.k,
                ca = processedPacket.ca,
                ph = processedPacket.ph
            )
        } catch (e: Exception) {
            Log.e("DeviceViewModel", "创建 DataPointEntity 时出错", e)
            return null
        }
    }

    private fun recordPoint(point: DataPointEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            recordRepository.insertOnlyPoints(listOf(point))
        }
    }
}

/**
 * 辅助函数：将 10 字节的数组转换为 5 个十进制整数的字符串
 */
private fun ByteArray.toDecimalShortsString(): String {
    if (this.size != 10) return "Invalid Packet (len: ${this.size})"
    return try {
        val buffer = ByteBuffer.wrap(this).order(ByteOrder.BIG_ENDIAN)
        val shorts = ShortArray(5)
        buffer.asShortBuffer().get(shorts)
        // 将有符号 Short 转换为无符号 Int (0-65535) 再转为 String
        shorts.joinToString(separator = ", ") { (it.toInt() and 0xFFFF).toString() }
    } catch (e: Exception) {
        "Parsing Error"
    }
}