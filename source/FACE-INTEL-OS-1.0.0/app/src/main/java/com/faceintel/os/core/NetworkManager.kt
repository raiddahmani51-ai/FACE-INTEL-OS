package com.faceintel.os.core

enum class NetworkType { NONE, WIFI, MOBILE, ETHERNET }

data class NetworkStatus(
    val connected: Boolean,
    val type: NetworkType,
    val metered: Boolean
)

class NetworkManager {
    private var status = NetworkStatus(false, NetworkType.NONE, false)

    @Synchronized
    fun update(connected: Boolean, type: NetworkType, metered: Boolean): Boolean {
        if (!connected && type != NetworkType.NONE) return false
        if (connected && type == NetworkType.NONE) return false
        status = NetworkStatus(connected, type, metered)
        return true
    }

    @Synchronized fun getStatus(): NetworkStatus = status
    @Synchronized fun disconnect() {
        status = NetworkStatus(false, NetworkType.NONE, false)
    }
}
