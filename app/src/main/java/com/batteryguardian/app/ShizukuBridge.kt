package com.batteryguardian.app

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

class ShizukuBridge {
    companion object { const val REQUEST_CODE = 4107 }

    fun isRunning(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = isRunning() && runCatching {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun requestPermission() {
        if (!isRunning() || hasPermission()) return
        if (!runCatching { Shizuku.shouldShowRequestPermissionRationale() }.getOrDefault(false)) {
            Shizuku.requestPermission(REQUEST_CODE)
        }
    }

    fun privilegeSource(): String = when {
        !isRunning() -> "Shizuku غير متصل"
        !hasPermission() -> "الإذن غير ممنوح"
        Shizuku.getUid() == 0 -> "صلاحية Root عبر Shizuku"
        Shizuku.getUid() == 2000 -> "صلاحية ADB عبر Shizuku"
        else -> "Shizuku UID ${Shizuku.getUid()}"
    }
}
