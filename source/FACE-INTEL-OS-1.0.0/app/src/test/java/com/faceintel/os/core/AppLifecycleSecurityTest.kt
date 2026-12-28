package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class AppLifecycleSecurityTest {

    @Test
    fun lifecycleTransitionsAreValidated() {
        val manager = AppLifecycleManager()
        assertTrue(manager.create("app.one"))
        assertFalse(manager.create("app.one"))
        assertFalse(manager.pause("app.one"))

        assertTrue(manager.start("app.one"))
        assertEquals(AppLifecycleState.RUNNING, manager.get("app.one")?.state)

        assertTrue(manager.pause("app.one"))
        assertTrue(manager.resume("app.one"))
        assertTrue(manager.stop("app.one"))
        assertEquals(AppLifecycleState.STOPPED, manager.get("app.one")?.state)
    }

    @Test
    fun crashedAppCanBeRecovered() {
        val manager = AppLifecycleManager()
        assertTrue(manager.create("app.two"))
        assertTrue(manager.start("app.two"))
        assertTrue(manager.crash("app.two"))
        assertEquals(AppLifecycleState.CRASHED, manager.get("app.two")?.state)
        assertTrue(manager.recoverAfterCrash("app.two"))
        assertEquals(AppLifecycleState.RUNNING, manager.get("app.two")?.state)
    }

    @Test
    fun sandboxDeniesByDefaultAndSupportsRevocation() {
        val sandbox = AppSandbox()
        assertFalse(sandbox.isAllowed("app.one", "files", "read"))
        assertTrue(sandbox.grant("app.one", "files", "read"))
        assertTrue(sandbox.isAllowed("app.one", "files", "read"))
        assertTrue(sandbox.revoke("app.one", "files", "read"))
        assertFalse(sandbox.isAllowed("app.one", "files", "read"))
    }

    @Test
    fun sandboxRejectsEmptyIdentifiers() {
        val sandbox = AppSandbox()
        assertFalse(sandbox.grant("", "files", "read"))
        assertFalse(sandbox.isAllowed("app", "", "read"))
    }
}
