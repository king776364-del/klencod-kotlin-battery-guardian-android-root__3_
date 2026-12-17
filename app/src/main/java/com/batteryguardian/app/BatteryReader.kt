package com.batteryguardian.app

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

class BatteryReader(private val context: Context) {
    fun read(): BatterySnapshot {
        val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val manager = context.getSystemService(BatteryManager::class.java)

        val level = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else -1
        val statusCode = status?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = statusCode == BatteryManager.BATTERY_STATUS_CHARGING ||
            statusCode == BatteryManager.BATTERY_STATUS_FULL

        val plugged = status?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "شاحن AC"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "لاسلكي"
            BatteryManager.BATTERY_PLUGGED_DOCK -> "قاعدة شحن"
            else -> "غير متصل"
        }

        val temperature = status?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            ?.takeUnless { it == Int.MIN_VALUE }
            ?.div(10f)
        val voltage = status?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
            ?.takeUnless { it <= 0 }
            ?.div(1000f)

        fun intProperty(id: Int): Int? = runCatching { manager.getIntProperty(id) }
            .getOrNull()?.takeUnless { it == Int.MIN_VALUE || it < 0 }

        val currentMa = intProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)?.div(1000)
        val chargeCounterMah = intProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)?.div(1000)
        val health = when (status?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "جيدة"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "حرارة مرتفعة"
            BatteryManager.BATTERY_HEALTH_DEAD -> "تالفة"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "جهد مرتفع"
            BatteryManager.BATTERY_HEALTH_COLD -> "باردة جدًا"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "عطل غير محدد"
            else -> "غير معروفة"
        }

        return BatterySnapshot(
            percent = percent,
            isCharging = charging,
            chargingSource = source,
            temperatureC = temperature,
            voltageV = voltage,
            currentMa = currentMa,
            chargeCounterMah = chargeCounterMah,
            health = health,
            technology = status?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)
        )
    }
}
