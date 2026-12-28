package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class MemoryManagerTest {

    @Test
    fun reserveMemorySuccessfully() {
        val manager = MemoryManager(1024)

        assertTrue(manager.reserve("system", 256))
        assertEquals(256L, manager.usedBytes())
        assertEquals(768L, manager.freeBytes())
    }

    @Test
    fun rejectReservationBeyondCapacity() {
        val manager = MemoryManager(1024)

        assertFalse(manager.reserve("system", 2048))
        assertEquals(0L, manager.usedBytes())
    }

    @Test
    fun releaseReservedMemory() {
        val manager = MemoryManager(1024)
        manager.reserve("system", 256)

        assertTrue(manager.release("system"))
        assertEquals(0L, manager.usedBytes())
        assertEquals(1024L, manager.freeBytes())
    }

    @Test
    fun rejectDuplicateOwner() {
        val manager = MemoryManager(1024)

        assertTrue(manager.reserve("system", 256))
        assertFalse(manager.reserve("system", 128))
        assertEquals(256L, manager.usedBytes())
    }

    @Test
    fun snapshotReportsAllocations() {
        val manager = MemoryManager(1024)
        manager.reserve("system", 256)
        manager.reserve("interface", 128)

        val report = manager.snapshot()

        assertEquals(1024L, report.capacityBytes)
        assertEquals(384L, report.usedBytes)
        assertEquals(640L, report.freeBytes)
        assertEquals(2, report.allocations.size)
    }

    @Test
    fun releaseAllClearsMemory() {
        val manager = MemoryManager(1024)
        manager.reserve("system", 256)
        manager.reserve("interface", 128)

        assertEquals(384L, manager.releaseAll())
        assertEquals(0L, manager.usedBytes())
    }
}
