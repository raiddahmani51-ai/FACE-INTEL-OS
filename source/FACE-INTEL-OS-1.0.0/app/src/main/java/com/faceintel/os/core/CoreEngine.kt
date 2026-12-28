package com.faceintel.os.core

enum class ServiceState {
    STOPPED,
    STARTING,
    RUNNING,
    STOPPING,
    FAILED
}

interface FaceIntelService {
    fun onStart()
    fun onStop()
}

class CoreEngine {

    private val services = mutableMapOf<String, FaceIntelService>()
    private val states = mutableMapOf<String, ServiceState>()

    val version: String = "1.0.0"
    val systemName: String = "FACE INTEL OS"

    @Synchronized
    fun registerService(name: String, service: FaceIntelService): Boolean {
        if (name.isBlank() || services.containsKey(name)) {
            return false
        }

        services[name] = service
        states[name] = ServiceState.STOPPED
        return true
    }

    @Synchronized
    fun startService(name: String): Boolean {
        val service = services[name] ?: return false

        if (states[name] == ServiceState.RUNNING) {
            return true
        }

        states[name] = ServiceState.STARTING

        return try {
            service.onStart()
            states[name] = ServiceState.RUNNING
            true
        } catch (error: Exception) {
            states[name] = ServiceState.FAILED
            false
        }
    }

    @Synchronized
    fun stopService(name: String): Boolean {
        val service = services[name] ?: return false

        if (states[name] != ServiceState.RUNNING) {
            return false
        }

        states[name] = ServiceState.STOPPING

        return try {
            service.onStop()
            states[name] = ServiceState.STOPPED
            true
        } catch (error: Exception) {
            states[name] = ServiceState.FAILED
            false
        }
    }

    @Synchronized
    fun getServiceState(name: String): ServiceState? {
        return states[name]
    }

    @Synchronized
    fun getRegisteredServices(): List<String> {
        return services.keys.toList()
    }
}
