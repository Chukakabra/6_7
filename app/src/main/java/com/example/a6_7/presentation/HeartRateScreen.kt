package com.example.a6_7.presentation

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a6_7.data.BleRepository
import com.example.a6_7.utils.rememberBluetoothPermissionsState
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeartRateScreen() {
    val context = LocalContext.current
    val viewModel: HeartRateViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return HeartRateViewModel(context) as T
            }
        }
    )

    val permissionsGranted = rememberBluetoothPermissionsState()
    val scannedDevices by viewModel.scannedDevices.collectAsState()
    val heartRate by viewModel.heartRate.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("BLE Heart Rate Monitor") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Карточка пульса
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Heart Rate",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (connectionState == BleRepository.ConnectionState.CONNECTED) "$heartRate bpm" else "---",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = when (connectionState) {
                            BleRepository.ConnectionState.DISCONNECTED -> "Disconnected"
                            BleRepository.ConnectionState.CONNECTING -> "Connecting..."
                            BleRepository.ConnectionState.CONNECTED -> "Connected"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Кнопки
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.startScan() },
                    modifier = Modifier.weight(1f),
                    enabled = permissionsGranted && connectionState != BleRepository.ConnectionState.CONNECTED
                ) {
                    Text("Start Scan")
                }
                Button(
                    onClick = { viewModel.disconnect() },
                    modifier = Modifier.weight(1f),
                    enabled = connectionState == BleRepository.ConnectionState.CONNECTED
                ) {
                    Text("Disconnect")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Список устройств
            Text("Devices found:", style = MaterialTheme.typography.titleSmall)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(scannedDevices) { device ->
                    DeviceCard(
                        device = device,
                        isEnabled = permissionsGranted && connectionState != BleRepository.ConnectionState.CONNECTED,
                        onClick = { viewModel.connectToDevice(device) }
                    )
                }
            }
        }
    }
}

@Composable
fun DeviceCard(device: BluetoothDevice, isEnabled: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isEnabled) { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(device.name ?: "Unknown Device", style = MaterialTheme.typography.bodyLarge)
            Text(device.address, style = MaterialTheme.typography.bodySmall)
        }
    }
}
