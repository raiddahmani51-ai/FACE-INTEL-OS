package com.faceintel.os.core

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class SystemKernelTest {

    private fun newKernel(): SystemKernel {
        return SystemKernel(
            storageRoot = File(
                System.getProperty("java.io.tmpdir"),
                "face-intel-kernel-test"
            )
        )
    }

    @Test
    fun initializeRegistersAllModules() {
        val kernel = newKernel()

        assertTrue(kernel.initialize())
        assertTrue(kernel.snapshot().initialized)
        assertEquals(12, kernel.core.getRegisteredServices().size)
    }

    @Test
    fun startStartsAllModules() {
        val kernel = newKernel()

        assertTrue(kernel.start())

        val report = kernel.snapshot()
        assertTrue(report.running)
        assertEquals(12, report.diagnostics.runningServices)
        assertTrue(report.diagnostics.healthy)
    }

    @Test
    fun startIsSafeToRepeat() {
        val kernel = newKernel()

        assertTrue(kernel.start())
        assertTrue(kernel.start())
        assertEquals(12, kernel.snapshot().diagnostics.runningServices)
    }

    @Test
    fun stopStopsAllModules() {
        val kernel = newKernel()

        assertTrue(kernel.start())
        assertTrue(kernel.stop())

        val report = kernel.snapshot()
        assertFalse(report.running)
        assertEquals(0, report.diagnostics.runningServices)
    }

    @Test
    fun managersAreConnectedToKernel() {
        val kernel = newKernel()

        assertTrue(kernel.apps.register("test.app", "Test App"))
        assertTrue(kernel.processes.register("p1", "Test Process"))
        assertTrue(kernel.memory.reserve("test.app", 1024))

        val report = kernel.snapshot()

        assertEquals(1, report.appCount)
        assertEquals(1, report.processCount)
        assertEquals(1024L, report.memory.usedBytes)
    }
}
