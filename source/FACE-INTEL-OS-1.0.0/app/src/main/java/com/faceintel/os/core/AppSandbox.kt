package com.faceintel.os.core

class AppSandbox(
    private val security: SecurityManager = SecurityManager()
) {
    fun grant(appId: String, resource: String, action: String): Boolean =
        security.setRule(appId, resource, action, true)

    fun revoke(appId: String, resource: String, action: String): Boolean =
        security.revoke(appId, resource, action)

    fun isAllowed(appId: String, resource: String, action: String): Boolean {
        if (appId.isBlank() || resource.isBlank() || action.isBlank()) return false
        return security.isAllowed(appId, resource, action)
    }

    fun clearApp(appId: String) {
        if (appId.isNotBlank()) security.clearApp(appId)
    }
}
