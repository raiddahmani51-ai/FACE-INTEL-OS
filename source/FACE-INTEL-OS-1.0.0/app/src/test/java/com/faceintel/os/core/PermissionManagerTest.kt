package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class PermissionManagerTest {
    @Test fun grantAndRevokeWork() {
        val manager = PermissionManager()
        assertTrue(manager.setPermission("app.one", SystemPermission.CAMERA, PermissionDecision.GRANTED))
        assertEquals(PermissionDecision.GRANTED, manager.getPermission("app.one", SystemPermission.CAMERA))
        assertTrue(manager.revoke("app.one", SystemPermission.CAMERA))
        assertNull(manager.getPermission("app.one", SystemPermission.CAMERA))
    }

    @Test fun permissionsAreSeparatedByApp() {
        val manager = PermissionManager()
        manager.setPermission("app.one", SystemPermission.FILES, PermissionDecision.GRANTED)
        assertNull(manager.getPermission("app.two", SystemPermission.FILES))
    }
}
