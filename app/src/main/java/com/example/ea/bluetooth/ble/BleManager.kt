package com.example.ea.bluetooth.ble

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresPermission
import java.util.UUID

class BleManager(
    private val context: Context,
    private val serviceUUID: UUID,
    private val notifyCharUUID: UUID, // ✅ 修改：专门用于 Notify
    private val writeCharUUID: UUID   // ✅ 新增：专门用于 Write
) {
    private var bluetoothGatt: BluetoothGatt? = null
    private var onDataReceived: ((ByteArray) -> Unit)? = null
    private var onConnectSuccess: (() -> Unit)? = null
    private var onConnectFailed: (() -> Unit)? = null

    // ✅ 新增：持有特征的引用
    private var notifyCharacteristic: BluetoothGattCharacteristic? = null
    private var writeCharacteristic: BluetoothGattCharacteristic? = null

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun connect(device: BluetoothDevice, onConnected: () -> Unit, onFailed: () -> Unit) {
        onConnectSuccess = onConnected
        onConnectFailed = onFailed
        bluetoothGatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                Log.d("BleManager", "BLE Connected")
                gatt.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                Log.d("BleManager", "BLE Disconnected")
                onConnectFailed?.invoke() // ✅ 在断开连接时也通知
            }
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT) // ✅ setNotification 需要权限
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val service = gatt.getService(serviceUUID)
                if (service == null) {
                    Log.e("BleManager", "Service $serviceUUID not found")
                    onConnectFailed?.invoke()
                    return
                }

                // ✅ 获取两个特征
                notifyCharacteristic = service.getCharacteristic(notifyCharUUID)
                writeCharacteristic = service.getCharacteristic(writeCharUUID)

                if (notifyCharacteristic == null || writeCharacteristic == null) {
                    Log.e("BleManager", "Characteristics not found (Notify: $notifyCharacteristic, Write: $writeCharacteristic)")
                    onConnectFailed?.invoke()
                    return
                }

                // ✅ 自动启用通知
                setNotification(true)
                onConnectSuccess?.invoke()

            } else {
                Log.w("BleManager", "onServicesDiscovered received: $status")
                onConnectFailed?.invoke()
            }
        }

        // ✅ 修改：onCharacteristicChanged 现在是 V6 (API 33) 的，使用旧版兼容
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            super.onCharacteristicChanged(gatt, characteristic, value)
            if (characteristic.uuid == notifyCharUUID) {
                onDataReceived?.invoke(value)
            }
        }

        // 兼容 API < 33
        @Deprecated("Used in API level 21-32")
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            super.onCharacteristicChanged(gatt, characteristic)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                if (characteristic.uuid == notifyCharUUID) {
                    onDataReceived?.invoke(characteristic.value)
                }
            }
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun setNotification(enable: Boolean) {
        if (notifyCharacteristic == null) return

        bluetoothGatt?.setCharacteristicNotification(notifyCharacteristic, enable)
        val descriptor = notifyCharacteristic?.getDescriptor(UUID.fromString(CLIENT_CONFIG_UUID))
        descriptor?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                bluetoothGatt?.writeDescriptor(it,
                    if (enable) BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE else BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE
                )
            } else {
                it.value = if (enable) BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE else BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE
                bluetoothGatt?.writeDescriptor(it)
            }
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun send(data: ByteArray) {
        if (writeCharacteristic == null || bluetoothGatt == null) return

        // ✅ 使用 WH-BLE103 文档中指定的 Write Without Response [cite: 4261]
        writeCharacteristic!!.writeType = BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            bluetoothGatt?.writeCharacteristic(writeCharacteristic!!, data, writeCharacteristic!!.writeType)
        } else {
            writeCharacteristic!!.value = data
            bluetoothGatt?.writeCharacteristic(writeCharacteristic)
        }
    }

    fun setDataListener(callback: (ByteArray) -> Unit) {
        this.onDataReceived = callback
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun disconnect() {
        bluetoothGatt?.disconnect() // ✅ 调用 disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
    }

    companion object {
        private const val CLIENT_CONFIG_UUID = "00002902-0000-1000-8000-00805f9b34fb"
    }
}