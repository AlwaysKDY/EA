package com.example.ea.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.withTimeoutOrNull

class BluetoothManager(private val context: Context) {

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

    // 当前已连接设备名
    val connectedDeviceName = MutableStateFlow<String?>(null)

    // UUID：标准串口服务（SPP）协议 UUID
    private val sppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private var socket: BluetoothSocket? = null

    /**
     * 获取已配对蓝牙设备名称列表
     */
    @RequiresApi(Build.VERSION_CODES.S)
    fun getBondedDevices(): Flow<List<String>> = flow {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            emit(emptyList()) // 权限未获取，返回空
            return@flow
        }

        val result = bluetoothAdapter?.bondedDevices?.map { it.name } ?: emptyList()
        emit(result)
    }

    /**
     * 尝试连接指定设备名称（需已配对）
     */
    @RequiresApi(Build.VERSION_CODES.S)
    suspend fun connectToDevice(deviceName: String): Boolean {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) return false

        val device = bluetoothAdapter?.bondedDevices?.find { it.name == deviceName }
        if (device == null) return false

        return try {
            socket = device.createRfcommSocketToServiceRecord(sppUuid)
            bluetoothAdapter?.cancelDiscovery()

            // ✅ 增加超时处理（5秒）
            val success = withTimeoutOrNull(5000) {
                socket?.connect()
                true
            } ?: false

            if (success) {
                connectedDeviceName.value = device.name
            }

            success
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    fun sendCommand(bytes: ByteArray): Boolean {
        return try {
            socket?.outputStream?.write(bytes)
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    fun readResponse(): ByteArray? {
        return try {
            val buffer = ByteArray(1024)
            val length = socket?.inputStream?.read(buffer) ?: -1
            if (length > 0) buffer.copyOf(length) else null
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    /**
     * 主动断开连接
     */
    fun disconnect() {
        try {
            socket?.close()
            connectedDeviceName.value = null
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    /**
     * 判断当前是否已连接
     */
    fun isConnected(): Boolean {
        return socket?.isConnected == true
    }
}
