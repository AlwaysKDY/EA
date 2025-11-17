package com.example.ea.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager as AndroidBluetoothManager // ✅ 别名
import android.bluetooth.BluetoothSocket
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import com.example.ea.bluetooth.ble.BleManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.util.UUID
import kotlin.coroutines.resume

class BluetoothManager(private val context: Context) {

    enum class BluetoothMode {
        SPP, BLE
    }

    // ✅ 从 Context 获取 BluetoothAdapter
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? AndroidBluetoothManager
        bluetoothManager?.adapter
    }

    // ✅ 获取 BLE 扫描器
    private val bleScanner by lazy {
        bluetoothAdapter?.bluetoothLeScanner
    }

    // ... (SPP 和 BLE UUIDs 保持不变)
    private val sppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val bleServiceUuid: UUID = UUID.fromString("0003cdd0-0000-1000-8000-00805f9b0131")
    private val bleNotifyCharUuid: UUID = UUID.fromString("0003cdd1-0000-1000-8000-00805f9b0131")
    private val bleWriteCharUuid: UUID = UUID.fromString("0003cdd2-0000-1000-8000-00805f9b0131")


    private var socket: BluetoothSocket? = null
    private var bleManager: BleManager? = null

    private var currentMode: BluetoothMode = BluetoothMode.BLE

    val connectedDeviceName = MutableStateFlow<String?>(null)

    private var onDataReceivedCallback: ((ByteArray) -> Unit)? = null

    fun setMode(mode: BluetoothMode) {
        currentMode = mode
    }

    @RequiresPermission(allOf = [Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT])
    fun scanForBleDevices(scanPeriod: Long = 3000): Flow<String> = callbackFlow {
        if (bleScanner == null || bluetoothAdapter?.isEnabled == false) {
            Log.w("BluetoothManager", "BLE Scanner not available or Bluetooth disabled")
            close(IllegalStateException("BLE Scanner not available"))
            return@callbackFlow
        }

        val scanSettings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        val scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                super.onScanResult(callbackType, result)
                val device = result.device
                // ✅ 过滤掉没有名字的设备
                if (device != null && !device.name.isNullOrBlank()) {
                    val identifier = "${device.name}|${device.address}"
                    trySend(identifier) // ✅ 发送 "Name|Address"
                }
            }

            override fun onBatchScanResults(results: List<ScanResult>) {
                super.onBatchScanResults(results)
                results.forEach { result ->
                    val device = result.device
                    if (device != null && !device.name.isNullOrBlank()) {
                        val identifier = "${device.name}|${device.address}"
                        trySend(identifier)
                    }
                }
            }

            override fun onScanFailed(errorCode: Int) {
                super.onScanFailed(errorCode)
                Log.e("BluetoothManager", "BLE Scan Failed with code: $errorCode")
                close(RuntimeException("BLE Scan Failed with code: $errorCode"))
            }
        }

        bleScanner?.startScan(null, scanSettings, scanCallback)
        Log.d("BluetoothManager", "BLE Scan started...")

        // ✅ 在指定时间后停止扫描
        delay(scanPeriod)
        bleScanner?.stopScan(scanCallback)
        Log.d("BluetoothManager", "BLE Scan stopped.")
        close() // ✅ 关闭 Flow

        // ✅ 确保协程取消时停止扫描
        awaitClose {
            Log.d("BluetoothManager", "BLE Scan flow closing, stopping scan.")
            bleScanner?.stopScan(scanCallback)
        }
    }


    @RequiresApi(Build.VERSION_CODES.S)
    fun getBondedDevices(): Flow<List<String>> = flow {
        // ... (此函数逻辑保持不变)
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            emit(emptyList())
            return@flow
        }
        val result = bluetoothAdapter?.bondedDevices?.mapNotNull {
            if (it.name.isNullOrBlank()) null else "${it.name}|${it.address}"
        } ?: emptyList()
        emit(result)
    }

    @RequiresApi(Build.VERSION_CODES.S)
    suspend fun connectToDevice(deviceIdentifier: String): Boolean {
        // ... (此函数逻辑保持不变)
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) return false

        val deviceAddress = deviceIdentifier.split("|").lastOrNull() ?: return false

        // ✅ 修改：现在需要用 adapter 通过 address 获取 device 对象
        val device: BluetoothDevice?
        try {
            device = bluetoothAdapter?.getRemoteDevice(deviceAddress)
        } catch (e: IllegalArgumentException) {
            Log.e("BluetoothManager", "Invalid Bluetooth address", e)
            return false
        }

        if (device == null) {
            Log.e("BluetoothManager", "Device not found with address: $deviceAddress")
            return false
        }

        disconnect()

        return when (currentMode) {
            BluetoothMode.SPP -> connectSpp(device)
            BluetoothMode.BLE -> connectBle(device)
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private suspend fun connectSpp(device: BluetoothDevice): Boolean {
        // ... (SPP 逻辑保持不变)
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
    private suspend fun connectBle(device: BluetoothDevice): Boolean =
        suspendCancellableCoroutine { continuation ->
            bleManager = BleManager(context, bleServiceUuid, bleNotifyCharUuid, bleWriteCharUuid)

            val onConnected = {
                connectedDeviceName.value = device.name
                // ✅ 设置数据监听器
                bleManager?.setDataListener { data ->
                    onDataReceivedCallback?.invoke(data)
                }
                if (continuation.isActive) {
                    continuation.resume(true)
                }
            }

            val onFailed = {
                if (continuation.isActive) {
                    continuation.resume(false)
                }
            }

            bleManager?.connect(device, onConnected, onFailed)

            continuation.invokeOnCancellation {
                disconnect()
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

    // ✅ 新增：将 ViewModel 的监听器传递给 BleManager
    fun setDataListener(callback: (ByteArray) -> Unit) {
        this.onDataReceivedCallback = callback
        // 如果 BleManager 已经连接，则立即设置
        bleManager?.setDataListener(callback)
    }


    // ✅ 移除 readResponse() 的 BLE 逻辑，因为它与事件驱动模型冲突
    fun readResponse(): ByteArray? {
        return try {
            when (currentMode) {
                BluetoothMode.SPP -> {
                    val buffer = ByteArray(1024)
                    val length = socket?.inputStream?.read(buffer) ?: -1
                    if (length > 0) buffer.copyOf(length) else null
                }
                BluetoothMode.BLE -> {
                    // BLE 不应使用轮询读取
                    // throw NotImplementedError("BLE does not support polling readResponse(). Use setDataListener instead.")
                    null // 返回 null 以避免崩溃
                }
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
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            socket = null
            bleManager = null
            connectedDeviceName.value = null
        }
    }
}