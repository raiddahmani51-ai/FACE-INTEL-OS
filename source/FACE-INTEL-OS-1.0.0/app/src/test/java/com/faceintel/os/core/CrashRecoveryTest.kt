package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class CrashRecoveryTest {

    @Test
    fun crashIsRecordedAndRecovered() {
        val lifecycle = AppLifecycleManager()
        val reporter = CrashReporter()
        val recovery = AppRecoveryManager(lifecycle, reporter)

        assertTrue(lifecycle.create("app.one"))
        assertTrue(lifecycle.start("app.one"))
        assertTrue(recovery.handleCrash("app.one", "Test failure"))

        assertEquals(AppLifecycleState.RUNNING, lifecycle.get("app.one")?.state)
        assertEquals(1, recovery.attemptsFor("app.one"))
        assertTrue(reporter.latestForApp("app.one")!!.recovered)
    }

    @Test
    fun recoveryStopsAfterConfiguredLimit() {
        val lifecycle = AppLifecycleManager()
        val reporter = CrashReporter()
        val recovery = AppRecoveryManager(lifecycle, reporter, maxAttempts = 1)

        assertTrue(lifecycle.create("app.two"))
        assertTrue(lifecycle.start("app.two"))
        assertTrue(recovery.handleCrash("app.two", "First crash"))

        assertTrue(lifecycle.crash("app.two"))
        assertFalse(recovery.handleCrash("app.two", "Second crash"))
        assertEquals(1, recovery.attemptsFor("app.two"))
        assertEquals(AppLifecycleState.CRASHED, lifecycle.get("app.two")?.state)
    }

    @Test
    fun reporterRejectsInvalidRecords() {
        val reporter = CrashReporter()
        assertNull(reporter.record("", "failure"))
        assertNull(reporter.record("app", ""))
        assertTrue(reporter.getAll().isEmpty())
    }

    @Test
    fun recoveryRejectsUnknownApp() {
        val recovery = AppRecoveryManager(AppLifecycleManager(), CrashReporter())
        assertFalse(recovery.handleCrash("missing.app", "failure"))
    }
}
