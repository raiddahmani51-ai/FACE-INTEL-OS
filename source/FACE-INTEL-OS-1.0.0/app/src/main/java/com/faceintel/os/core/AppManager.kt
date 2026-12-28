package com.faceintel.os.core

enum class AppState { AVAILABLE, INSTALLED, DISABLED }

data class ManagedApp(
    val appId: String,
    val name: String,
    val state: AppState
)

class AppManager {
    private val apps = linkedMapOf<String, ManagedApp>()

    @Synchronized
    fun register(appId: String, name: String): Boolean {
        if (appId.isBlank() || name.isBlank() || apps.containsKey(appId)) return false
        apps[appId] = ManagedApp(appId, name, AppState.AVAILABLE)
        return true
    }

    @Synchronized
    fun install(appId: String): Boolean = change(appId, AppState.INSTALLED)

    @Synchronized
    fun disable(appId: String): Boolean = change(appId, AppState.DISABLED)

    @Synchronized
    fun enable(appId: String): Boolean = change(appId, AppState.INSTALLED)

    private fun change(id: String, state: AppState): Boolean {
        val app = apps[id] ?: return false
        apps[id] = app.copy(state = state)
        return true
    }

    @Synchronized fun get(appId: String): ManagedApp? = apps[appId]
    @Synchronized fun getAll(): List<ManagedApp> = apps.values.toList()
}
