package com.example.ea.repository

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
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

    fun sendCommand(command: ByteArray): Boolean {
        return bluetoothManager.sendCommand(command)
    }

    fun readResponse(): ByteArray? {
        return bluetoothManager.readResponse()
    }

    fun disconnect() {
        bluetoothManager.disconnect()
    }
}
