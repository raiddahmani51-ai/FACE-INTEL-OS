package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class ThreadManagerTest {
    @Test fun lifecycleWorks() {
        val manager = ThreadManager()
        assertTrue(manager.create("t1", "Worker"))
        assertTrue(manager.start("t1"))
        assertEquals(ManagedThreadState.RUNNING, manager.get("t1")?.state)
        assertTrue(manager.pause("t1"))
        assertTrue(manager.resume("t1"))
        assertTrue(manager.terminate("t1"))
        assertEquals(ManagedThreadState.TERMINATED, manager.get("t1")?.state)
    }

    @Test fun rejectsDuplicateAndUnknownThreads() {
        val manager = ThreadManager()
        assertTrue(manager.create("t1", "Worker"))
        assertFalse(manager.create("t1", "Other"))
        assertFalse(manager.start("unknown"))
    }
}
