package com.example.ea.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import com.example.ea.bluetooth.CommandBuilder

class DeviceViewModel(application: Application) : AndroidViewModel(application) {

    private val deviceRepository = DeviceRepository(application.applicationContext)

    private val _deviceList = MutableStateFlow<List<String>>(emptyList())
    val deviceList: StateFlow<List<String>> = _deviceList

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected

    private val _currentDevice = MutableStateFlow<String?>(null)
    val currentDevice: StateFlow<String?> = _currentDevice

    private val _isConnecting = MutableStateFlow(false)
    val isConnecting: StateFlow<Boolean> = _isConnecting

    // 扫描设备
    @RequiresApi(Build.VERSION_CODES.S)
    fun scanDevices(context: Context) {
        viewModelScope.launch {
            deviceRepository.getDevices().collect { devices ->
                _deviceList.value = devices
                if (devices.isEmpty()) {
                    Toast.makeText(context, "未发现可用蓝牙设备", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // 连接设备
    @RequiresApi(Build.VERSION_CODES.S)
    fun connectToDevice(deviceName: String, context: Context) {
        viewModelScope.launch {
            _isConnecting.value = true
            val success = deviceRepository.connectToDevice(deviceName)
            _isConnecting.value = false

            if (success) {
                _isConnected.value = true
                _currentDevice.value = deviceName
                Toast.makeText(context, "连接成功：$deviceName", Toast.LENGTH_SHORT).show()
            } else {
                _isConnected.value = false
                _currentDevice.value = null
                Toast.makeText(context, "❌ 连接失败，请检查设备", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val _isDetecting = MutableStateFlow(false)
    val isDetecting: StateFlow<Boolean> = _isDetecting

    fun sendTimedDetection(intervalSeconds: Int) {
        val cmd = CommandBuilder.build(0x01, intervalSeconds.toByte())
        viewModelScope.launch {
            deviceRepository.sendCommand(cmd)
            _isDetecting.value = true
        }
    }

    fun sendContinuousDetection(durationSeconds: Int) {
        val cmd = CommandBuilder.build(0x02, durationSeconds.toByte())
        viewModelScope.launch {
            deviceRepository.sendCommand(cmd)
            _isDetecting.value = true
        }
    }

    fun sendStopCommand() {
        val cmd = CommandBuilder.build(0x03, 0x00)
        viewModelScope.launch {
            deviceRepository.sendCommand(cmd)
            _isDetecting.value = false
        }
    }

    fun handleResponseIfAny() {
        viewModelScope.launch {
            if (!isConnected.value) return@launch
            val raw = deviceRepository.readResponse()
            if (raw != null) {
                // TODO: val point = parse(raw)
                // TODO: recordPoint(point)
            }
        }
    }

    // 断开连接
    fun disconnectDevice() {
        deviceRepository.disconnect()
        _isConnected.value = false
        _currentDevice.value = null
        _isConnecting.value = false
    }
}
