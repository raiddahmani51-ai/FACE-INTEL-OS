package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class CpuManagerTest {
    @Test
    fun acceptsValidUsage() {
        val cpu = CpuManager(8)
        assertTrue(cpu.updateUsage(65.5))
        assertEquals(65.5, cpu.snapshot().usagePercent, 0.001)
        assertEquals(8, cpu.snapshot().availableCores)
        assertTrue(cpu.snapshot().updated)
    }

    @Test
    fun rejectsInvalidUsage() {
        val cpu = CpuManager()
        assertFalse(cpu.updateUsage(-1.0))
        assertFalse(cpu.updateUsage(101.0))
        assertFalse(cpu.updateUsage(Double.NaN))
        assertFalse(cpu.snapshot().updated)
    }
}
