package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class ProcessSchedulerTest {
    @Test
    fun higherPriorityRunsFirst() {
        val scheduler = ProcessScheduler()
        assertTrue(scheduler.enqueue("low", ProcessPriority.LOW))
        assertTrue(scheduler.enqueue("critical", ProcessPriority.CRITICAL))
        assertTrue(scheduler.enqueue("normal", ProcessPriority.NORMAL))

        assertEquals("critical", scheduler.next()?.processId)
        assertEquals("normal", scheduler.next()?.processId)
        assertEquals("low", scheduler.next()?.processId)
        assertNull(scheduler.next())
    }

    @Test
    fun samePriorityUsesFifo() {
        val scheduler = ProcessScheduler()
        scheduler.enqueue("first", ProcessPriority.HIGH)
        scheduler.enqueue("second", ProcessPriority.HIGH)

        assertEquals("first", scheduler.next()?.processId)
        assertEquals("second", scheduler.next()?.processId)
    }

    @Test
    fun rejectsDuplicatesAndBlankIds() {
        val scheduler = ProcessScheduler()
        assertFalse(scheduler.enqueue(""))
        assertTrue(scheduler.enqueue("one"))
        assertFalse(scheduler.enqueue("one"))
        assertEquals(1, scheduler.size())
    }

    @Test
    fun cancelRemovesTask() {
        val scheduler = ProcessScheduler()
        scheduler.enqueue("one")
        assertTrue(scheduler.cancel("one"))
        assertFalse(scheduler.cancel("one"))
        assertEquals(0, scheduler.size())
    }
}
