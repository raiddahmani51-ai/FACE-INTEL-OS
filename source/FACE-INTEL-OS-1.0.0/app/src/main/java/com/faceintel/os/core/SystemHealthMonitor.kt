package com.faceintel.os.core

enum class SystemHealthLevel {
    HEALTHY, WARNING, CRITICAL
}

data class SystemHealthReport(
    val level: SystemHealthLevel,
    val diagnostics: DiagnosticReport,
    val resources: ResourceSnapshot,
    val battery: BatteryStatus,
    val policy: ResourcePolicyReport,
    val issues: List<String>
)

class SystemHealthMonitor(
    private val core: CoreEngine,
    private val resources: ResourceMonitor,
    private val battery: BatteryManager,
    private val policies: ResourcePolicyManager = ResourcePolicyManager()
) {
    fun inspect(): SystemHealthReport {
        val diagnosticReport = SystemDiagnostics(core).runCheck()
        val resourceReport = resources.snapshot()
        val batteryStatus = battery.getStatus()

        val policyReport = policies.evaluate(
            resourceReport.cpu,
            resourceReport.memory,
            batteryStatus
        )

        val issues = buildList {
            if (diagnosticReport.failedServices > 0) {
                add("failed_services:${diagnosticReport.failedServices}")
            }
            addAll(policyReport.alerts)
            if (
                resourceReport.totalProcesses > 0 &&
                resourceReport.runningProcesses == 0
            ) {
                add("no_running_processes")
            }
        }

        val level = when {
            !diagnosticReport.healthy -> SystemHealthLevel.CRITICAL
            policyReport.cpuLevel == ResourceAlertLevel.CRITICAL -> SystemHealthLevel.CRITICAL
            policyReport.memoryLevel == ResourceAlertLevel.CRITICAL -> SystemHealthLevel.CRITICAL
            policyReport.batteryLevel == ResourceAlertLevel.CRITICAL -> SystemHealthLevel.CRITICAL
            issues.isNotEmpty() -> SystemHealthLevel.WARNING
            else -> SystemHealthLevel.HEALTHY
        }

        return SystemHealthReport(
            level,
            diagnosticReport,
            resourceReport,
            batteryStatus,
            policyReport,
            issues
        )
    }
}
