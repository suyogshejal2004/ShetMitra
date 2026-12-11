package com.suyogshejal.shetmitra.core.auth

actual fun createPlatformAuthGateway(): AuthGateway = UnconfiguredAuthGateway()
