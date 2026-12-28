package com.faceintel.os.core

class SystemSettings {
    private val settings = mutableMapOf<String, String>()

    @Synchronized
    fun set(key: String, value: String): Boolean {
        if (key.isBlank()) return false
        settings[key] = value
        return true
    }

    @Synchronized
    fun get(key: String): String? = settings[key]

    @Synchronized
    fun remove(key: String): Boolean = settings.remove(key) != null

    @Synchronized
    fun getAll(): Map<String, String> = settings.toMap()

    @Synchronized
    fun clear() {
        settings.clear()
    }
}
