package com.example.a6_7.domain

data class HeartRateDevice(
    val name: String?,
    val address: String,
    var heartRate: Int = 0,
    var isConnected: Boolean = false
)