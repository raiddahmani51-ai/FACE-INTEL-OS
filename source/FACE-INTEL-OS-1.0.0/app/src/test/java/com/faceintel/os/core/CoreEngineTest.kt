package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class CoreEngineTest {

    private class TestService : FaceIntelService {
        var started = false
        var stopped = false

        override fun onStart() {
            started = true
        }

        override fun onStop() {
            stopped = true
        }
    }

    @Test
    fun registerAndStartService() {
        val core = CoreEngine()
        val service = TestService()

        assertTrue(core.registerService("TestService", service))
        assertTrue(core.startService("TestService"))
        assertTrue(service.started)
        assertEquals(ServiceState.RUNNING, core.getServiceState("TestService"))
    }

    @Test
    fun stopRunningService() {
        val core = CoreEngine()
        val service = TestService()

        core.registerService("TestService", service)
        core.startService("TestService")

        assertTrue(core.stopService("TestService"))
        assertTrue(service.stopped)
        assertEquals(ServiceState.STOPPED, core.getServiceState("TestService"))
    }

    @Test
    fun rejectUnknownService() {
        val core = CoreEngine()

        assertFalse(core.startService("Unknown"))
    }

    @Test
    fun diagnosticsReportHealthySystem() {
        val core = CoreEngine()
        core.registerService("TestService", TestService())
        core.startService("TestService")

        val report = SystemDiagnostics(core).runCheck()

        assertEquals(1, report.registeredServices)
        assertEquals(1, report.runningServices)
        assertEquals(0, report.failedServices)
        assertTrue(report.healthy)
    }
}
