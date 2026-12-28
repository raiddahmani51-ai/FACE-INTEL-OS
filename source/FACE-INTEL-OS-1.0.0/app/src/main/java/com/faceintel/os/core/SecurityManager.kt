package com.faceintel.os.core

data class SecurityRule(
    val appId: String,
    val resource: String,
    val allowed: Boolean
)

class SecurityManager {
    private val rules = mutableMapOf<Triple<String, String, String>, Boolean>()

    @Synchronized
    fun setRule(appId: String, resource: String, action: String, allowed: Boolean): Boolean {
        if (appId.isBlank() || resource.isBlank() || action.isBlank()) return false
        rules[Triple(appId, resource, action)] = allowed
        return true
    }

    @Synchronized
    fun isAllowed(appId: String, resource: String, action: String): Boolean =
        rules[Triple(appId, resource, action)] ?: false

    @Synchronized
    fun revoke(appId: String, resource: String, action: String): Boolean =
        rules.remove(Triple(appId, resource, action)) != null

    @Synchronized
    fun clearApp(appId: String) {
        rules.keys.removeAll { it.first == appId }
    }
}
