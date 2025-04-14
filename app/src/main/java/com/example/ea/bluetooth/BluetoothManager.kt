package com.example.ea.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import com.example.ea.bluetooth.ble.BleManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.util.UUID

class BluetoothManager(private val context: Context) {

    enum class BluetoothMode {
        SPP, BLE
    }

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

    private val sppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val bleServiceUuid: UUID = UUID.fromString("0000ffe0-0000-1000-8000-00805f9b34fb")
    private val bleCharUuid: UUID = UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb")

    private var socket: BluetoothSocket? = null
    private var bleManager: BleManager? = null

    private var currentMode: BluetoothMode = BluetoothMode.BLE

    val connectedDeviceName = MutableStateFlow<String?>(null)
    private var latestBleResponse: ByteArray? = null

    fun setMode(mode: BluetoothMode) {
        currentMode = mode
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun getBondedDevices(): Flow<List<String>> = flow {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            emit(emptyList())
            return@flow
        }

        val result = bluetoothAdapter?.bondedDevices?.map { it.name } ?: emptyList()
        emit(result)
    }

    @RequiresApi(Build.VERSION_CODES.S)
    suspend fun connectToDevice(deviceName: String): Boolean {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) return false

        val device = bluetoothAdapter?.bondedDevices?.find { it.name == deviceName }
        if (device == null) return false

        return when (currentMode) {
            BluetoothMode.SPP -> connectSpp(device)
            BluetoothMode.BLE -> connectBle(device)
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private suspend fun connectSpp(device: BluetoothDevice): Boolean {
        return try {
            socket = device.createRfcommSocketToServiceRecord(sppUuid)

            if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT)
                == PackageManager.PERMISSION_GRANTED
            ) {
                bluetoothAdapter?.cancelDiscovery()
            }

            val success = withTimeoutOrNull(5000) {
                socket?.connect()
                true
            } == true

            if (success) {
                connectedDeviceName.value = device.name
            }

            success
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private suspend fun connectBle(device: BluetoothDevice): Boolean {
        return try {
            bleManager = BleManager(context, bleServiceUuid, bleCharUuid)
            var connected = false

            bleManager?.connect(device, onConnected = {
                bleManager?.setNotification(true)
                bleManager?.setDataListener {
                    latestBleResponse = it
                }
                connectedDeviceName.value = device.name
                connected = true
            }, onFailed = {
                connected = false
            })

            // 简单延迟后检查（也可改为 callback 触发式通知）
            withTimeoutOrNull(5000) {
                while (!connected) {
                    Thread.sleep(100)
                }
            }

            connected
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun sendCommand(bytes: ByteArray): Boolean {
        return try {
            when (currentMode) {
                BluetoothMode.SPP -> socket?.outputStream?.write(bytes)
                BluetoothMode.BLE -> bleManager?.send(bytes)
            }
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    fun readResponse(): ByteArray? {
        return try {
            when (currentMode) {
                BluetoothMode.SPP -> {
                    val buffer = ByteArray(1024)
                    val length = socket?.inputStream?.read(buffer) ?: -1
                    if (length > 0) buffer.copyOf(length) else null
                }
                BluetoothMode.BLE -> latestBleResponse
            }
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun disconnect() {
        try {
            when (currentMode) {
                BluetoothMode.SPP -> socket?.close()
                BluetoothMode.BLE -> bleManager?.disconnect()
            }
            connectedDeviceName.value = null
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun isConnected(): Boolean {
        return when (currentMode) {
            BluetoothMode.SPP -> socket?.isConnected == true
            BluetoothMode.BLE -> connectedDeviceName.value != null
        }
    }
}
