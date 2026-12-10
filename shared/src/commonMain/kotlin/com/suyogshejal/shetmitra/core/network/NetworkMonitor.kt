package com.suyogshejal.shetmitra.core.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NetworkStatus {
    ONLINE,
    OFFLINE,
    UNKNOWN,
}

/**
 * Platform-independent network availability abstraction for offline-first workflows.
 */
interface NetworkMonitor {
    val status: StateFlow<NetworkStatus>
    val isOnline: Boolean get() = status.value == NetworkStatus.ONLINE
    fun refresh()
}

class StaticNetworkMonitor(
    initialStatus: NetworkStatus = NetworkStatus.ONLINE,
) : NetworkMonitor {
    private val _status = MutableStateFlow(initialStatus)
    override val status: StateFlow<NetworkStatus> = _status.asStateFlow()

    fun setStatus(newStatus: NetworkStatus) {
        _status.value = newStatus
    }

    override fun refresh() = Unit
}

expect fun createPlatformNetworkMonitor(): NetworkMonitor
