package com.faceintel.os.core

enum class ProcessState {
    CREATED, RUNNING, STOPPED, FAILED
}

data class ManagedProcess(
    val id: String,
    val name: String,
    val state: ProcessState
)

class ProcessManager {
    private val processes = linkedMapOf<String, ManagedProcess>()

    @Synchronized
    fun register(id: String, name: String): Boolean {
        if (id.isBlank() || name.isBlank()) return false
        if (processes.containsKey(id)) return false

        processes[id] = ManagedProcess(id, name, ProcessState.CREATED)
        return true
    }

    @Synchronized
    fun start(id: String): Boolean {
        val process = processes[id] ?: return false
        if (process.state == ProcessState.RUNNING) return false
        processes[id] = process.copy(state = ProcessState.RUNNING)
        return true
    }

    @Synchronized
    fun stop(id: String): Boolean {
        val process = processes[id] ?: return false
        if (process.state != ProcessState.RUNNING) return false
        processes[id] = process.copy(state = ProcessState.STOPPED)
        return true
    }

    @Synchronized
    fun remove(id: String): Boolean {
        return processes.remove(id) != null
    }

    @Synchronized
    fun get(id: String): ManagedProcess? = processes[id]

    @Synchronized
    fun getAll(): List<ManagedProcess> = processes.values.toList()
}
