package com.faceintel.os.core

enum class SystemPermission {
    CAMERA, MICROPHONE, FILES, NOTIFICATIONS, NETWORK
}

enum class PermissionDecision {
    GRANTED, DENIED
}

data class PermissionGrant(
    val appId: String,
    val permission: SystemPermission,
    val decision: PermissionDecision
)

class PermissionManager {
    private val grants = mutableMapOf<Pair<String, SystemPermission>, PermissionDecision>()

    @Synchronized
    fun setPermission(
        appId: String,
        permission: SystemPermission,
        decision: PermissionDecision
    ): Boolean {
        if (appId.isBlank()) return false
        grants[appId to permission] = decision
        return true
    }

    @Synchronized
    fun getPermission(
        appId: String,
        permission: SystemPermission
    ): PermissionDecision? = grants[appId to permission]

    @Synchronized
    fun revoke(appId: String, permission: SystemPermission): Boolean =
        grants.remove(appId to permission) != null

    @Synchronized
    fun getAppPermissions(appId: String): List<PermissionGrant> =
        grants.filterKeys { it.first == appId }.map { (key, decision) ->
            PermissionGrant(key.first, key.second, decision)
        }
}
