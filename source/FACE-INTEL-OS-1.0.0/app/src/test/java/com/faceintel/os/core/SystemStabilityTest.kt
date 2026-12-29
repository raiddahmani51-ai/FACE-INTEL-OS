package com.faceintel.os.core

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class SystemStabilityTest {

    @Test
    fun memoryPressureDetectsWarningAndCritical() {
        val memory = MemoryManager(1000)
        val manager = MemoryPressureManager(memory)

        assertEquals(MemoryPressureLevel.NORMAL, manager.evaluate().level)
        assertTrue(memory.reserve("warning", 800))
        assertEquals(MemoryPressureLevel.WARNING, manager.evaluate().level)

        assertTrue(memory.release("warning"))
        assertTrue(memory.reserve("critical", 950))
        assertEquals(MemoryPressureLevel.CRITICAL, manager.evaluate().level)
    }

    @Test
    fun resourcePoliciesDetectCpuMemoryAndBatteryAlerts() {
        val policies = ResourcePolicyManager()
        val memory = MemoryManager(1000)
        assertTrue(memory.reserve("app", 950))

        val report = policies.evaluate(
            CpuSnapshot(96.0, 4, true),
            memory.snapshot(),
            BatteryStatus(5, false, 30f)
        )

        assertEquals(ResourceAlertLevel.CRITICAL, report.cpuLevel)
        assertEquals(ResourceAlertLevel.CRITICAL, report.memoryLevel)
        assertEquals(ResourceAlertLevel.CRITICAL, report.batteryLevel)
        assertEquals(3, report.alerts.size)
    }

    @Test
    fun chargingBatteryDoesNotTriggerLowBatteryAlert() {
        val policies = ResourcePolicyManager()
        val report = policies.evaluate(
            CpuSnapshot(10.0, 4, true),
            MemoryManager(1000).snapshot(),
            BatteryStatus(5, true, 30f)
        )

        assertEquals(ResourceAlertLevel.NORMAL, report.batteryLevel)
    }

    @Test
    fun healthMonitorReportsHealthySystem() {
        val core = CoreEngine()
        val memory = MemoryManager(4096)
        val cpu = CpuManager(4)
        val processes = ProcessManager()
        val battery = BatteryManager()

        assertTrue(cpu.updateUsage(20.0))
        assertTrue(processes.register("system", "System process"))
        assertTrue(processes.start("system"))

        val monitor = SystemHealthMonitor(
            core,
            ResourceMonitor(cpu, memory, processes),
            battery
        )

        assertEquals(SystemHealthLevel.HEALTHY, monitor.inspect().level)
    }

    @Test
    fun stabilityPublishesOnlyWhenHealthLevelChanges() {
        val core = CoreEngine()
        val memory = MemoryManager(1000)
        val cpu = CpuManager(2)
        val processes = ProcessManager()
        val battery = BatteryManager()
        val events = EventManager()
        val received = mutableListOf<String>()

        assertTrue(cpu.updateUsage(10.0))
        assertTrue(events.subscribe("system.health.changed", "test") {
            received.add(it)
        })

        val monitor = SystemHealthMonitor(
            core,
            ResourceMonitor(cpu, memory, processes),
            battery
        )
        val stability = SystemStabilityManager(monitor, events)

        stability.evaluate()
        stability.evaluate()

        assertEquals(listOf("HEALTHY"), received)

        assertTrue(cpu.updateUsage(99.0))
        stability.evaluate()

        assertEquals(
            listOf("HEALTHY", "CRITICAL"),
            received
        )
    }

    @Test
    fun failedKernelServiceMakesHealthCritical() {
        val core = CoreEngine()
        assertTrue(core.registerService("test", object : FaceIntelService {
            override fun onStart() {
                error("simulated failure")
            }
            override fun onStop() = Unit
        }))
        assertFalse(core.startService("test"))

        val monitor = SystemHealthMonitor(
            core,
            ResourceMonitor(
                CpuManager(),
                MemoryManager(),
                ProcessManager()
            ),
            BatteryManager()
        )

        assertEquals(SystemHealthLevel.CRITICAL, monitor.inspect().level)
    }
}
