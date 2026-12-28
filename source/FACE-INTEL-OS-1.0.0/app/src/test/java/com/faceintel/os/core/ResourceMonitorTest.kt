package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class ResourceMonitorTest {
    @Test
    fun combinesResourceSnapshots() {
        val cpu = CpuManager(4)
        val memory = MemoryManager(4096)
        val processes = ProcessManager()

        assertTrue(cpu.updateUsage(42.0))
        assertTrue(memory.reserve("app.one", 1024))
        assertTrue(processes.register("p1", "Running process"))
        assertTrue(processes.register("p2", "Stopped process"))
        assertTrue(processes.start("p1"))

        val monitor = ResourceMonitor(cpu, memory, processes)
        val report = monitor.snapshot()

        assertEquals(42.0, report.cpu.usagePercent, 0.001)
        assertEquals(1024L, report.memory.usedBytes)
        assertEquals(2, report.totalProcesses)
        assertEquals(1, report.runningProcesses)
    }
}
