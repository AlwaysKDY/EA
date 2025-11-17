package com.example.ea.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker.PERMISSION_GRANTED
import androidx.core.location.LocationManagerCompat

/**
 * 一个智能的权限请求 Composable。
 * 它会依次检查 1. 权限, 2. 蓝牙状态, 3. 定位服务状态。
 * 只有所有条件都满足时，才会显示 [content]。
 */
@Composable
fun BluetoothPermissionBox(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val bluetoothAdapter = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    // --- 1. 权限列表 ---
    val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // Android 12 (API 31) 及以上
        listOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION // ✅ A12+ 扫描也需要
        )
    } else {
        // Android 11 (API 30) 及以下
        listOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN,
            Manifest.permission.ACCESS_FINE_LOCATION // ✅ A11- 扫描需要
        )
    }

    var hasPermissions by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasPermissions = results.all { it.value }
    }

    // --- 2. 状态检查 ---
    // 检查权限是否已授予
    fun checkPermissions(): Boolean {
        return permissions.all {
            ContextCompat.checkSelfPermission(context, it) == PERMISSION_GRANTED
        }
    }

    // 检查蓝牙是否开启
    var isBluetoothEnabled by rememberSaveable {
        mutableStateOf(bluetoothAdapter?.isEnabled == true)
    }

    // 检查定位 (GPS) 是否开启
    var isLocationEnabled by rememberSaveable {
        mutableStateOf(isLocationProviderEnabled(context))
    }

    val btEnableLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // 检查蓝牙是否真的被打开了
        isBluetoothEnabled = bluetoothAdapter?.isEnabled == true
    }

    // --- 3. 初始效果 ---
    LaunchedEffect(Unit) {
        hasPermissions = checkPermissions()
        if (!hasPermissions) {
            permissionLauncher.launch(permissions.toTypedArray())
        }
    }

    // --- 4. 渲染 UI ---
    if (!hasPermissions) {
        // 状态 1: 缺少权限
        PermissionDeniedContent { permissionLauncher.launch(permissions.toTypedArray()) }
    } else if (!isBluetoothEnabled) {
        // 状态 2: 蓝牙未开启
        BluetoothDisabledContent {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            btEnableLauncher.launch(enableBtIntent)
        }
    } else if (!isLocationEnabled && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        // 状态 3: Android 11- 缺少定位服务 (GPS)
        LocationDisabledContent {
            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            context.startActivity(intent)
        }
    } else {
        // 完美状态: 显示应用内容
        content()
    }
}

private fun isLocationProviderEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return LocationManagerCompat.isLocationEnabled(locationManager)
}

// --- 下面是用于显示提示的 UI ---

@Composable
private fun PermissionDeniedContent(onRequest: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("权限请求")
        Spacer(modifier = Modifier.height(8.dp))
        Text("应用需要蓝牙和定位权限才能扫描和连接设备。")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRequest) {
            Text("授予权限")
        }
    }
}

@Composable
private fun BluetoothDisabledContent(onEnable: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("蓝牙已关闭")
        Spacer(modifier = Modifier.height(8.dp))
        Text("请打开蓝牙以扫描设备。")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onEnable) {
            Text("打开蓝牙")
        }
    }
}

@Composable
private fun LocationDisabledContent(onEnable: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("定位服务已关闭")
        Spacer(modifier = Modifier.height(8.dp))
        Text("在 Android 11 及更早版本上，需要打开定位服务(GPS)才能扫描BLE设备。")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onEnable) {
            Text("打开定位设置")
        }
    }
}