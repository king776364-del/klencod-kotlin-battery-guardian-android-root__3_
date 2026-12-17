package com.batteryguardian.app

data class BatterySnapshot(
    val percent: Int,
    val isCharging: Boolean,
    val chargingSource: String,
    val temperatureC: Float?,
    val voltageV: Float?,
    val currentMa: Int?,
    val chargeCounterMah: Int?,
    val health: String,
    val technology: String?
)
