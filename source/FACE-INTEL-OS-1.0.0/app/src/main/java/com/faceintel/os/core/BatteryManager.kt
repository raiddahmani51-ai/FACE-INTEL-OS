package com.faceintel.os.core

data class BatteryStatus(
    val level: Int,
    val charging: Boolean,
    val temperatureCelsius: Float
)

class BatteryManager {
    private var status = BatteryStatus(100, false, 25f)

    @Synchronized
    fun update(level: Int, charging: Boolean, temperatureCelsius: Float): Boolean {
        if (level !in 0..100 || temperatureCelsius !in -50f..120f) return false
        status = BatteryStatus(level, charging, temperatureCelsius)
        return true
    }

    @Synchronized fun getStatus(): BatteryStatus = status
}
