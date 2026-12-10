package com.suyogshejal.shetmitra.core.network

actual fun createPlatformNetworkMonitor(): NetworkMonitor = StaticNetworkMonitor(NetworkStatus.UNKNOWN)
