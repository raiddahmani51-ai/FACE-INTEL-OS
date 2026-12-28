package com.faceintel.os.core

class EventManager {
    private val listeners = mutableMapOf<String, MutableMap<String, (String) -> Unit>>()

    @Synchronized
    fun subscribe(event: String, listenerId: String, callback: (String) -> Unit): Boolean {
        if (event.isBlank() || listenerId.isBlank()) return false
        val group = listeners.getOrPut(event) { mutableMapOf() }
        if (group.containsKey(listenerId)) return false
        group[listenerId] = callback
        return true
    }

    @Synchronized
    fun unsubscribe(event: String, listenerId: String): Boolean =
        listeners[event]?.remove(listenerId) != null

    fun publish(event: String, payload: String) {
        val callbacks = synchronized(this) { listeners[event]?.values?.toList() ?: emptyList() }
        callbacks.forEach { it(payload) }
    }

    @Synchronized fun listenerCount(event: String): Int = listeners[event]?.size ?: 0
}
