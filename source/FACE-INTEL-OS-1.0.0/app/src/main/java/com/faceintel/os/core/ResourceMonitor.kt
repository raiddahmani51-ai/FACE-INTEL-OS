package com.faceintel.os.core

data class ResourceSnapshot(
    val cpu: CpuSnapshot,
    val memory: MemorySnapshot,
    val totalProcesses: Int,
    val runningProcesses: Int
)

class ResourceMonitor(
    private val cpu: CpuManager,
    private val memory: MemoryManager,
    private val processes: ProcessManager
) {
    fun snapshot(): ResourceSnapshot {
        val allProcesses = processes.getAll()

        return ResourceSnapshot(
            cpu = cpu.snapshot(),
            memory = memory.snapshot(),
            totalProcesses = allProcesses.size,
            runningProcesses = allProcesses.count {
                it.state == ProcessState.RUNNING
            }
        )
    }
}
