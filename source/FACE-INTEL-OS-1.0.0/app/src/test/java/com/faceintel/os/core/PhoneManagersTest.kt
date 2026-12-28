package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.nio.file.Files

class PhoneManagersTest {
    @Test fun storageWritesReadsAndBlocksTraversal() {
        val root = Files.createTempDirectory("ficg-storage").toFile()
        val storage = StorageManager(root)
        assertTrue(storage.write("docs/test.txt", "hello"))
        assertEquals("hello", storage.read("docs/test.txt"))
        assertFalse(storage.write("../outside.txt", "bad"))
        assertNull(storage.read("../outside.txt"))
        assertTrue(storage.delete("docs/test.txt"))
        root.deleteRecursively()
    }

    @Test fun appLifecycleIsTracked() {
        val manager = AppManager()
        assertTrue(manager.register("app.one", "Example"))
        assertTrue(manager.install("app.one"))
        assertEquals(AppState.INSTALLED, manager.get("app.one")?.state)
        assertTrue(manager.disable("app.one"))
        assertEquals(AppState.DISABLED, manager.get("app.one")?.state)
    }

    @Test fun securityDefaultsToDeny() {
        val manager = SecurityManager()
        assertFalse(manager.isAllowed("app", "files", "read"))
        assertTrue(manager.setRule("app", "files", "read", true))
        assertTrue(manager.isAllowed("app", "files", "read"))
        assertTrue(manager.revoke("app", "files", "read"))
        assertFalse(manager.isAllowed("app", "files", "read"))
    }

    @Test fun updateStateChanges() {
        val manager = UpdateManager()
        assertTrue(manager.offer("1.1.0", "System update"))
        assertTrue(manager.setState(UpdateState.READY))
        assertEquals(UpdateState.READY, manager.getUpdate()?.state)
    }

    @Test fun networkRejectsInvalidState() {
        val manager = NetworkManager()
        assertFalse(manager.update(true, NetworkType.NONE, false))
        assertTrue(manager.update(true, NetworkType.WIFI, false))
        assertEquals(NetworkType.WIFI, manager.getStatus().type)
        manager.disconnect()
        assertFalse(manager.getStatus().connected)
    }

    @Test fun batteryValidatesValues() {
        val manager = BatteryManager()
        assertTrue(manager.update(75, true, 31f))
        assertEquals(75, manager.getStatus().level)
        assertFalse(manager.update(120, false, 25f))
    }

    @Test fun eventsCanBePublishedAndRemoved() {
        val manager = EventManager()
        var received = ""
        assertTrue(manager.subscribe("boot", "listener1") { received = it })
        manager.publish("boot", "ready")
        assertEquals("ready", received)
        assertTrue(manager.unsubscribe("boot", "listener1"))
        assertEquals(0, manager.listenerCount("boot"))
    }
}
