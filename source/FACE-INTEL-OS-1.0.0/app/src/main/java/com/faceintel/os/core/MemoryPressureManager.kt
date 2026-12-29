package com.faceintel.os.core

enum class MemoryPressureLevel {
    NORMAL, WARNING, CRITICAL
}

data class MemoryPressureReport(
    val usedPercent: Double,
    val level: MemoryPressureLevel,
    val usedBytes: Long,
    val freeBytes: Long
)

class MemoryPressureManager(
    private val memory: MemoryManager,
    private val warningThreshold: Double = 75.0,
    private val criticalThreshold: Double = 90.0
) {
    init {
        require(warningThreshold.isFinite())
        require(criticalThreshold.isFinite())
        require(warningThreshold in 0.0..100.0)
        require(criticalThreshold in 0.0..100.0)
        require(criticalThreshold >= warningThreshold)
    }

    fun evaluate(): MemoryPressureReport {
        val snapshot = memory.snapshot()
        val used = snapshot.usedBytes
        val percent = used.toDouble() / snapshot.capacityBytes * 100.0

        val level = when {
            percent >= criticalThreshold -> MemoryPressureLevel.CRITICAL
            percent >= warningThreshold -> MemoryPressureLevel.WARNING
            else -> MemoryPressureLevel.NORMAL
        }

        return MemoryPressureReport(
            usedPercent = percent,
            level = level,
            usedBytes = used,
            freeBytes = snapshot.freeBytes
        )
    }
}
