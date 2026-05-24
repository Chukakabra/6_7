package com.example.a6_7.utils

import android.Manifest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.google.accompanist.permissions.*

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun rememberBluetoothPermissionsState(): Boolean {
    val bluetoothScanState = rememberPermissionState(Manifest.permission.BLUETOOTH_SCAN)
    val bluetoothConnectState = rememberPermissionState(Manifest.permission.BLUETOOTH_CONNECT)
    val fineLocationState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    val allGranted = bluetoothScanState.status.isGranted &&
            bluetoothConnectState.status.isGranted &&
            fineLocationState.status.isGranted

    LaunchedEffect(Unit) {
        if (!bluetoothScanState.status.isGranted) {
            bluetoothScanState.launchPermissionRequest()
        }
        if (!bluetoothConnectState.status.isGranted) {
            bluetoothConnectState.launchPermissionRequest()
        }
        if (!fineLocationState.status.isGranted) {
            fineLocationState.launchPermissionRequest()
        }
    }

    return allGranted
}