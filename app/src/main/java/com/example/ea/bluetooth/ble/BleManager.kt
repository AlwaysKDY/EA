package com.example.ea.bluetooth.ble

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log
import androidx.annotation.RequiresPermission
import java.util.UUID

class BleManager(
    private val context: Context,
    private val serviceUUID: UUID,
    private val characteristicUUID: UUID
) {
    private var bluetoothGatt: BluetoothGatt? = null
    private var onDataReceived: ((ByteArray) -> Unit)? = null
    private var onConnectSuccess: (() -> Unit)? = null
    private var onConnectFailed: (() -> Unit)? = null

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
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                onConnectSuccess?.invoke()
            } else {
                onConnectFailed?.invoke()
            }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            onDataReceived?.invoke(characteristic.value)
        }

        override fun onCharacteristicRead(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                onDataReceived?.invoke(characteristic.value)
            }
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun setNotification(enable: Boolean) {
        val char = bluetoothGatt?.getService(serviceUUID)?.getCharacteristic(characteristicUUID)
        bluetoothGatt?.setCharacteristicNotification(char, enable)
        val descriptor = char?.getDescriptor(UUID.fromString(CLIENT_CONFIG_UUID))
        descriptor?.value = if (enable) BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE else BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE
        descriptor?.let { bluetoothGatt?.writeDescriptor(it) }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun send(data: ByteArray) {
        bluetoothGatt?.getService(serviceUUID)?.getCharacteristic(characteristicUUID)?.let {
            it.value = data
            bluetoothGatt?.writeCharacteristic(it)
        }
    }

    fun setDataListener(callback: (ByteArray) -> Unit) {
        this.onDataReceived = callback
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun disconnect() {
        bluetoothGatt?.close()
        bluetoothGatt = null
    }

    companion object {
        private const val CLIENT_CONFIG_UUID = "00002902-0000-1000-8000-00805f9b34fb"
    }
}
