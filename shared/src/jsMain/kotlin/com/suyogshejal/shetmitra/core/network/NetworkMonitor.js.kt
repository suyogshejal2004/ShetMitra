package com.suyogshejal.shetmitra.core.network

import kotlinx.browser.window
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private class JsNetworkMonitor : NetworkMonitor {
    private val _status = MutableStateFlow(readOnline())
    override val status: StateFlow<NetworkStatus> = _status.asStateFlow()

    override fun refresh() {
        _status.value = readOnline()
    }

    private fun readOnline(): NetworkStatus = runCatching {
        if (window.navigator.onLine) NetworkStatus.ONLINE else NetworkStatus.OFFLINE
    }.getOrDefault(NetworkStatus.UNKNOWN)
}

actual fun createPlatformNetworkMonitor(): NetworkMonitor = JsNetworkMonitor()
