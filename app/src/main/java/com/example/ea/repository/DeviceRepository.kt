package com.example.ea.repository

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import com.example.ea.bluetooth.BluetoothManager
import kotlinx.coroutines.flow.Flow

class DeviceRepository(context: Context) {

    private val bluetoothManager = BluetoothManager(context)

    // ✅ 新增：调用 BluetoothManager 的扫描功能
    @RequiresPermission(allOf = [Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT])
    fun scanForDevices(): Flow<String> {
        return bluetoothManager.scanForBleDevices()
    }

    // ✅ 重命名：getDevices -> getBondedDevices
    @RequiresApi(Build.VERSION_CODES.S)
    fun getBondedDevices(): Flow<List<String>> {
        return bluetoothManager.getBondedDevices()
    }

    @RequiresApi(Build.VERSION_CODES.S)
    suspend fun connectToDevice(deviceName: String): Boolean {
        return bluetoothManager.connectToDevice(deviceName)
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun sendCommand(command: ByteArray): Boolean {
        return bluetoothManager.sendCommand(command)
    }

    fun setDataListener(callback: (ByteArray) -> Unit) {
        bluetoothManager.setDataListener(callback)
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun disconnect() {
        bluetoothManager.disconnect()
    }

    fun setBluetoothMode(mode: BluetoothManager.BluetoothMode) {
        bluetoothManager.setMode(mode)
    }
}