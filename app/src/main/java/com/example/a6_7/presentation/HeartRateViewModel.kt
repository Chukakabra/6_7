package com.example.a6_7.presentation

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a6_7.data.BleRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HeartRateViewModel(context: Context) : ViewModel() {

    private val repository = BleRepository(context.applicationContext)

    val scannedDevices: StateFlow<List<BluetoothDevice>> = repository.scannedDevices
    val heartRate: StateFlow<Int> = repository.heartRate
    val connectionState: StateFlow<BleRepository.ConnectionState> = repository.connectionState

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    fun startScan() {
        repository.startScan()
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    fun stopScan() {
        repository.stopScan()
    }

    @RequiresPermission(allOf = [Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT])
    fun connectToDevice(device: BluetoothDevice) {
        repository.connectToDevice(device)
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun disconnect() {
        repository.disconnect()
    }

    @RequiresPermission(allOf = [Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT])
    override fun onCleared() {
        super.onCleared()
        repository.cleanup()
    }
}