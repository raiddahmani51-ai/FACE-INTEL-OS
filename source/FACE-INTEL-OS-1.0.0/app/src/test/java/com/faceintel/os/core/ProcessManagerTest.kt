package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class ProcessManagerTest {

    @Test
    fun registerProcess() {
        val manager = ProcessManager()
        assertTrue(manager.register("p1", "System"))
        assertEquals(ProcessState.CREATED, manager.get("p1")?.state)
    }

    @Test
    fun rejectDuplicateProcess() {
        val manager = ProcessManager()
        assertTrue(manager.register("p1", "System"))
        assertFalse(manager.register("p1", "Other"))
    }

    @Test
    fun startAndStopProcess() {
        val manager = ProcessManager()
        manager.register("p1", "System")

        assertTrue(manager.start("p1"))
        assertEquals(ProcessState.RUNNING, manager.get("p1")?.state)

        assertTrue(manager.stop("p1"))
        assertEquals(ProcessState.STOPPED, manager.get("p1")?.state)
    }

    @Test
    fun rejectUnknownProcess() {
        val manager = ProcessManager()
        assertFalse(manager.start("missing"))
        assertFalse(manager.stop("missing"))
    }

    @Test
    fun removeProcess() {
        val manager = ProcessManager()
        manager.register("p1", "System")

        assertTrue(manager.remove("p1"))
        assertNull(manager.get("p1"))
    }
}
