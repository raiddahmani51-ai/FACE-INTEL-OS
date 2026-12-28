package com.faceintel.os.core

data class CpuSnapshot(
    val usagePercent: Double,
    val availableCores: Int,
    val updated: Boolean
)

class CpuManager(
    private val coreCount: Int = 1
) {
    private var usage = 0.0
    private var updated = false

    init {
        require(coreCount > 0) { "Core count must be positive" }
    }

    @Synchronized
    fun updateUsage(percent: Double): Boolean {
        if (!percent.isFinite() || percent !in 0.0..100.0) return false
        usage = percent
        updated = true
        return true
    }

    @Synchronized
    fun snapshot(): CpuSnapshot {
        return CpuSnapshot(usage, coreCount, updated)
    }
}
