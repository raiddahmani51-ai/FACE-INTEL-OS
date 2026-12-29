package com.faceintel.os.core

enum class ResourceAlertLevel {
    NORMAL, WARNING, CRITICAL
}

data class ResourcePolicyReport(
    val cpuLevel: ResourceAlertLevel,
    val memoryLevel: ResourceAlertLevel,
    val batteryLevel: ResourceAlertLevel,
    val alerts: List<String>
)

class ResourcePolicyManager(
    private val cpuWarning: Double = 80.0,
    private val cpuCritical: Double = 95.0,
    private val memoryWarning: Double = 75.0,
    private val memoryCritical: Double = 90.0,
    private val batteryWarning: Int = 20,
    private val batteryCritical: Int = 10
) {
    init {
        require(cpuWarning.isFinite() && cpuCritical.isFinite())
        require(cpuWarning in 0.0..100.0 && cpuCritical in 0.0..100.0)
        require(cpuCritical >= cpuWarning)
        require(memoryWarning.isFinite() && memoryCritical.isFinite())
        require(memoryWarning in 0.0..100.0 && memoryCritical in 0.0..100.0)
        require(memoryCritical >= memoryWarning)
        require(batteryWarning in 0..100 && batteryCritical in 0..100)
        require(batteryCritical <= batteryWarning)
    }

    fun evaluate(
        cpu: CpuSnapshot,
        memory: MemorySnapshot,
        battery: BatteryStatus
    ): ResourcePolicyReport {
        val cpuLevel = level(cpu.usagePercent, cpuWarning, cpuCritical)
        val memoryPercent =
            memory.usedBytes.toDouble() / memory.capacityBytes * 100.0
        val memoryLevel = level(memoryPercent, memoryWarning, memoryCritical)

        val batteryLevel = when {
            battery.level <= batteryCritical && !battery.charging ->
                ResourceAlertLevel.CRITICAL
            battery.level <= batteryWarning && !battery.charging ->
                ResourceAlertLevel.WARNING
            else -> ResourceAlertLevel.NORMAL
        }

        val alerts = buildList {
            if (cpuLevel != ResourceAlertLevel.NORMAL) add("cpu:$cpuLevel")
            if (memoryLevel != ResourceAlertLevel.NORMAL) add("memory:$memoryLevel")
            if (batteryLevel != ResourceAlertLevel.NORMAL) add("battery:$batteryLevel")
        }

        return ResourcePolicyReport(
            cpuLevel,
            memoryLevel,
            batteryLevel,
            alerts
        )
    }

    private fun level(
        value: Double,
        warning: Double,
        critical: Double
    ): ResourceAlertLevel {
        require(value.isFinite() && value in 0.0..100.0)
        return when {
            value >= critical -> ResourceAlertLevel.CRITICAL
            value >= warning -> ResourceAlertLevel.WARNING
            else -> ResourceAlertLevel.NORMAL
        }
    }
}
