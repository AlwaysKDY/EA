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

    @RequiresApi(Build.VERSION_CODES.S)
    fun getDevices(): Flow<List<String>> {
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

    fun readResponse(): ByteArray? {
        return bluetoothManager.readResponse()
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun disconnect() {
        bluetoothManager.disconnect()
    }
}
