package com.suyogshejal.shetmitra.core.database

import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.sync.PendingOperation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class DatabaseConfig(
    val name: String = "shetkarimitra.db",
    val version: Int = 1,
)

interface DatabaseMigration {
    val fromVersion: Int
    val toVersion: Int
}

interface TransactionRunner {
    suspend fun <T> runInTransaction(block: suspend () -> T): T
}

/**
 * Stores offline-first pending operations until synchronized with the backend.
 */
interface PendingOperationStore {
    suspend fun enqueue(operation: PendingOperation): AppResult<Unit>
    suspend fun getPending(limit: Int = 50): AppResult<List<PendingOperation>>
    suspend fun markCompleted(operationId: String): AppResult<Unit>
    suspend fun recordFailure(operationId: String, error: String): AppResult<Unit>
    suspend fun countPending(): AppResult<Int>
    fun observePendingCount(): Flow<Int>
}

interface AppDatabaseFoundation {
    val config: DatabaseConfig
    val transactionRunner: TransactionRunner
    val pendingOperationStore: PendingOperationStore
}

class MutexTransactionRunner : TransactionRunner {
    private val mutex = Mutex()

    override suspend fun <T> runInTransaction(block: suspend () -> T): T = mutex.withLock {
        block()
    }
}

class InMemoryPendingOperationStore : PendingOperationStore {
    private val mutex = Mutex()
    private val items = linkedMapOf<String, PendingOperation>()
    private val pendingCount = MutableStateFlow(0)

    override suspend fun enqueue(operation: PendingOperation): AppResult<Unit> = mutex.withLock {
        items[operation.id] = operation
        pendingCount.value = items.size
        AppResult.Success(Unit)
    }

    override suspend fun getPending(limit: Int): AppResult<List<PendingOperation>> = mutex.withLock {
        val list = items.values
            .sortedBy { it.createdAtEpochMs }
            .take(limit.coerceAtLeast(0))
        AppResult.Success(list)
    }

    override suspend fun markCompleted(operationId: String): AppResult<Unit> = mutex.withLock {
        items.remove(operationId)
        pendingCount.value = items.size
        AppResult.Success(Unit)
    }

    override suspend fun recordFailure(operationId: String, error: String): AppResult<Unit> = mutex.withLock {
        val existing = items[operationId]
        if (existing != null) {
            items[operationId] = existing.copy(
                retryCount = existing.retryCount + 1,
                lastError = error,
            )
        }
        AppResult.Success(Unit)
    }

    override suspend fun countPending(): AppResult<Int> = mutex.withLock {
        AppResult.Success(items.size)
    }

    override fun observePendingCount(): Flow<Int> = pendingCount.asStateFlow()
}

expect fun createPlatformDatabase(dispatchers: DispatcherProvider): AppDatabaseFoundation
