package com.faceintel.os.core

enum class AppLifecycleState {
    CREATED, STARTING, RUNNING, PAUSED, STOPPING, STOPPED, CRASHED
}

data class AppLifecycleEntry(
    val appId: String,
    val state: AppLifecycleState
)

class AppLifecycleManager {
    private val apps = linkedMapOf<String, AppLifecycleEntry>()

    @Synchronized
    fun create(appId: String): Boolean {
        if (appId.isBlank() || apps.containsKey(appId)) return false
        apps[appId] = AppLifecycleEntry(appId, AppLifecycleState.CREATED)
        return true
    }

    @Synchronized
    fun start(appId: String): Boolean {
        val app = apps[appId] ?: return false
        if (app.state != AppLifecycleState.CREATED &&
            app.state != AppLifecycleState.STOPPED) return false
        apps[appId] = app.copy(state = AppLifecycleState.STARTING)
            .copy(state = AppLifecycleState.RUNNING)
        return true
    }

    @Synchronized
    fun pause(appId: String): Boolean =
        transition(appId, AppLifecycleState.RUNNING, AppLifecycleState.PAUSED)

    @Synchronized
    fun resume(appId: String): Boolean =
        transition(appId, AppLifecycleState.PAUSED, AppLifecycleState.RUNNING)

    @Synchronized
    fun stop(appId: String): Boolean {
        val app = apps[appId] ?: return false
        if (app.state != AppLifecycleState.RUNNING &&
            app.state != AppLifecycleState.PAUSED) return false
        apps[appId] = app.copy(state = AppLifecycleState.STOPPING)
            .copy(state = AppLifecycleState.STOPPED)
        return true
    }

    @Synchronized
    fun crash(appId: String): Boolean {
        val app = apps[appId] ?: return false
        if (app.state != AppLifecycleState.RUNNING &&
            app.state != AppLifecycleState.PAUSED &&
            app.state != AppLifecycleState.STARTING) return false
        apps[appId] = app.copy(state = AppLifecycleState.CRASHED)
        return true
    }

    @Synchronized
    fun recoverAfterCrash(appId: String): Boolean {
        val app = apps[appId] ?: return false
        if (app.state != AppLifecycleState.CRASHED) return false
        apps[appId] = app.copy(state = AppLifecycleState.STARTING)
            .copy(state = AppLifecycleState.RUNNING)
        return true
    }

    @Synchronized
    fun get(appId: String): AppLifecycleEntry? = apps[appId]

    @Synchronized
    fun getAll(): List<AppLifecycleEntry> = apps.values.toList()

    private fun transition(
        appId: String,
        expected: AppLifecycleState,
        next: AppLifecycleState
    ): Boolean {
        val app = apps[appId] ?: return false
        if (app.state != expected) return false
        apps[appId] = app.copy(state = next)
        return true
    }
}
