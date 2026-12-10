package com.suyogshejal.shetmitra.core.common

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Provides coroutine dispatchers for structured concurrency and testability.
 */
interface DispatcherProvider {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}

expect fun createDispatcherProvider(): DispatcherProvider
