package com.suyogshejal.shetmitra.core.auth

object IosAuthGatewayRegistry {
    var bridge: AuthGateway? = null
}

actual fun createPlatformAuthGateway(): AuthGateway =
    IosAuthGatewayRegistry.bridge ?: UnconfiguredAuthGateway()
