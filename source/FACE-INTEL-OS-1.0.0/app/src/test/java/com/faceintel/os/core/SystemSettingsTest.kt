package com.faceintel.os.core

import org.junit.Assert.*
import org.junit.Test

class SystemSettingsTest {
    @Test fun settingsCanBeStoredReadAndRemoved() {
        val settings = SystemSettings()
        assertTrue(settings.set("theme", "dark"))
        assertEquals("dark", settings.get("theme"))
        assertTrue(settings.remove("theme"))
        assertNull(settings.get("theme"))
    }

    @Test fun clearRemovesAllSettings() {
        val settings = SystemSettings()
        settings.set("language", "ar")
        settings.set("volume", "70")
        settings.clear()
        assertTrue(settings.getAll().isEmpty())
    }
}
