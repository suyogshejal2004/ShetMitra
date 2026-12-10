package com.suyogshejal.shetmitra.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AndroidNetworkMonitor(context: Context) : NetworkMonitor {
    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val _status = MutableStateFlow(readCurrentStatus())
    override val status: StateFlow<NetworkStatus> = _status.asStateFlow()

    override fun refresh() {
        _status.value = readCurrentStatus()
    }

    private fun readCurrentStatus(): NetworkStatus {
        val cm = connectivityManager ?: return NetworkStatus.UNKNOWN
        return runCatching {
            val network = cm.activeNetwork ?: return@runCatching NetworkStatus.OFFLINE
            val caps = cm.getNetworkCapabilities(network) ?: return@runCatching NetworkStatus.OFFLINE
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            if (hasInternet) NetworkStatus.ONLINE else NetworkStatus.OFFLINE
        }.getOrDefault(NetworkStatus.UNKNOWN)
    }
}

actual fun createPlatformNetworkMonitor(): NetworkMonitor = StaticNetworkMonitor(NetworkStatus.UNKNOWN)
