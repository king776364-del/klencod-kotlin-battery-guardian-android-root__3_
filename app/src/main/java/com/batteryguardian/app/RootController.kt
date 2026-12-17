package com.batteryguardian.app

import java.io.BufferedReader
import java.io.InputStreamReader

class RootController {
    data class Capability(
        val rootAvailable: Boolean,
        val currentLimitPaths: List<String>,
        val chargeLimitPaths: List<String>,
        val powerSaveAvailable: Boolean
    )

    private fun runRoot(command: String): String? = runCatching {
        val process = Runtime.getRuntime().exec(arrayOf("su", "-c", command))
        val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
        process.waitFor()
        output.trim().takeIf { process.exitValue() == 0 }
    }.getOrNull()

    fun detect(): Capability {
        val id = runRoot("id") ?: return Capability(false, emptyList(), emptyList(), false)
        if (!id.contains("uid=0")) return Capability(false, emptyList(), emptyList(), false)

        val paths = runRoot("find -L /sys/class/power_supply -type f 2>/dev/null")?.lines().orEmpty()
        val current = paths.filter {
            it.endsWith("constant_charge_current_max") || it.endsWith("input_current_limit")
        }.distinct()
        val limit = paths.filter {
            it.endsWith("charge_control_end_threshold") ||
                it.endsWith("charge_limit") ||
                it.endsWith("battery_charging_limit")
        }.distinct()
        return Capability(true, current, limit, true)
    }

    fun readValue(path: String): String? = runRoot("cat '$path'")
}
