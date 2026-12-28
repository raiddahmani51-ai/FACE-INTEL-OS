package com.faceintel.os.core

enum class ManagedThreadState {
    NEW, RUNNING, PAUSED, TERMINATED, FAILED
}

data class ManagedThread(
    val id: String,
    val name: String,
    var state: ManagedThreadState = ManagedThreadState.NEW
)

class ThreadManager {
    private val threads = mutableMapOf<String, ManagedThread>()

    @Synchronized
    fun create(id: String, name: String): Boolean {
        if (id.isBlank() || name.isBlank() || threads.containsKey(id)) return false
        threads[id] = ManagedThread(id, name)
        return true
    }

    @Synchronized
    fun start(id: String): Boolean {
        val thread = threads[id] ?: return false
        if (thread.state != ManagedThreadState.NEW) return false
        thread.state = ManagedThreadState.RUNNING
        return true
    }

    @Synchronized
    fun pause(id: String): Boolean {
        val thread = threads[id] ?: return false
        if (thread.state != ManagedThreadState.RUNNING) return false
        thread.state = ManagedThreadState.PAUSED
        return true
    }

    @Synchronized
    fun resume(id: String): Boolean {
        val thread = threads[id] ?: return false
        if (thread.state != ManagedThreadState.PAUSED) return false
        thread.state = ManagedThreadState.RUNNING
        return true
    }

    @Synchronized
    fun terminate(id: String): Boolean {
        val thread = threads[id] ?: return false
        if (thread.state == ManagedThreadState.TERMINATED) return false
        thread.state = ManagedThreadState.TERMINATED
        return true
    }

    @Synchronized
    fun get(id: String): ManagedThread? = threads[id]?.copy()

    @Synchronized
    fun getAll(): List<ManagedThread> = threads.values.map { it.copy() }
}
