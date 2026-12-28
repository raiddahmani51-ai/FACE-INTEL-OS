package com.faceintel.os.core

data class DiagnosticReport(
    val systemName: String,
    val version: String,
    val registeredServices: Int,
    val runningServices: Int,
    val failedServices: Int,
    val healthy: Boolean
)

class SystemDiagnostics(
    private val core: CoreEngine
) {

    fun runCheck(): DiagnosticReport {
        val services = core.getRegisteredServices()

        var running = 0
        var failed = 0

        services.forEach { name ->
            when (core.getServiceState(name)) {
                ServiceState.RUNNING -> running++
                ServiceState.FAILED -> failed++
                else -> Unit
            }
        }

        return DiagnosticReport(
            systemName = core.systemName,
            version = core.version,
            registeredServices = services.size,
            runningServices = running,
            failedServices = failed,
            healthy = failed == 0
        )
    }
}
