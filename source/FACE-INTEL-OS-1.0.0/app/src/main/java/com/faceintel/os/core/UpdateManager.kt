package com.faceintel.os.core

enum class UpdateState { IDLE, AVAILABLE, DOWNLOADING, READY, FAILED }

data class SystemUpdate(
    val version: String,
    val description: String,
    val state: UpdateState
)

class UpdateManager {
    private var update: SystemUpdate? = null

    @Synchronized
    fun offer(version: String, description: String): Boolean {
        if (version.isBlank() || description.isBlank()) return false
        update = SystemUpdate(version, description, UpdateState.AVAILABLE)
        return true
    }

    @Synchronized
    fun setState(state: UpdateState): Boolean {
        val current = update ?: return false
        update = current.copy(state = state)
        return true
    }

    @Synchronized fun getUpdate(): SystemUpdate? = update
    @Synchronized fun clear() { update = null }
}
