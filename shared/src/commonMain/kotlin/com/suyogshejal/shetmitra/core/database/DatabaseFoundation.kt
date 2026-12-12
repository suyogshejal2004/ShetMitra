package com.suyogshejal.shetmitra.core.database

import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.sync.PendingOperation
import com.suyogshejal.shetmitra.core.sync.PendingOperationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class DatabaseConfig(
    val name: String = "shetkarimitra.db",
    val version: Int = 7,
    val migrations: List<SchemaMigration> = DEFAULT_DATABASE_MIGRATIONS,
)

interface TransactionRunner {
    suspend fun <T> runInTransaction(block: suspend () -> T): T
}

interface AppMetadataStore {
    suspend fun put(key: String, value: String): AppResult<Unit>
    suspend fun get(key: String): AppResult<String?>
    suspend fun remove(key: String): AppResult<Unit>
    fun observe(key: String): Flow<String?>
}

interface PendingOperationStore {
    suspend fun enqueue(operation: PendingOperation): AppResult<Unit>
    suspend fun getPending(limit: Int = 50): AppResult<List<PendingOperation>>
    suspend fun getReadyPending(nowEpochMs: Long, limit: Int = 50): AppResult<List<PendingOperation>>
    suspend fun markInProgress(operationId: String, nowEpochMs: Long): AppResult<Unit>
    suspend fun markCompleted(operationId: String): AppResult<Unit>
    suspend fun recordFailure(
        operationId: String,
        error: String,
        nextRetryAtEpochMs: Long = 0L,
        nowEpochMs: Long = 0L,
    ): AppResult<Unit>
    suspend fun recoverStuckInProgress(nowEpochMs: Long): AppResult<Int>
    suspend fun countPending(): AppResult<Int>
    fun observePendingCount(): Flow<Int>
}

interface AppDatabaseFoundation {
    val config: DatabaseConfig
    val transactionRunner: TransactionRunner
    val metadataStore: AppMetadataStore
    val pendingOperationStore: PendingOperationStore
    val farmStore: FarmStore
    suspend fun close() {}
}

class MutexTransactionRunner : TransactionRunner {
    private val mutex = Mutex()

    override suspend fun <T> runInTransaction(block: suspend () -> T): T = mutex.withLock {
        block()
    }
}

class InMemoryAppMetadataStore : AppMetadataStore {
    private val mutex = Mutex()
    private val entries = linkedMapOf<String, String>()
    private val flows = linkedMapOf<String, MutableStateFlow<String?>>()

    override suspend fun put(key: String, value: String): AppResult<Unit> = mutex.withLock {
        entries[key] = value
        flows.getOrPut(key) { MutableStateFlow(value) }.value = value
        AppResult.Success(Unit)
    }

    override suspend fun get(key: String): AppResult<String?> = mutex.withLock {
        AppResult.Success(entries[key])
    }

    override suspend fun remove(key: String): AppResult<Unit> = mutex.withLock {
        entries.remove(key)
        flows[key]?.value = null
        AppResult.Success(Unit)
    }

    override fun observe(key: String): Flow<String?> =
        flows.getOrPut(key) { MutableStateFlow(entries[key]) }.asStateFlow()
}

class InMemoryPendingOperationStore : PendingOperationStore {
    private val mutex = Mutex()
    private val items = linkedMapOf<String, PendingOperation>()
    private val pendingCount = MutableStateFlow(0)

    override suspend fun enqueue(operation: PendingOperation): AppResult<Unit> = mutex.withLock {
        val duplicateKey = items.values.firstOrNull {
            it.entityType == operation.entityType &&
                it.entityId == operation.entityId &&
                it.operationType == operation.operationType
        }?.id
        if (duplicateKey != null && duplicateKey != operation.id) {
            items.remove(duplicateKey)
        }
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

    override suspend fun getReadyPending(nowEpochMs: Long, limit: Int): AppResult<List<PendingOperation>> = mutex.withLock {
        val list = items.values
            .filter {
                (it.status == PendingOperationStatus.PENDING || it.status == PendingOperationStatus.FAILED) &&
                    it.nextRetryAtEpochMs <= nowEpochMs
            }
            .sortedBy { it.createdAtEpochMs }
            .take(limit.coerceAtLeast(0))
        AppResult.Success(list)
    }

    override suspend fun markInProgress(operationId: String, nowEpochMs: Long): AppResult<Unit> = mutex.withLock {
        items[operationId]?.let {
            items[operationId] = it.copy(status = PendingOperationStatus.IN_PROGRESS, updatedAtEpochMs = nowEpochMs)
        }
        AppResult.Success(Unit)
    }

    override suspend fun markCompleted(operationId: String): AppResult<Unit> = mutex.withLock {
        items.remove(operationId)
        pendingCount.value = items.size
        AppResult.Success(Unit)
    }

    override suspend fun recordFailure(
        operationId: String,
        error: String,
        nextRetryAtEpochMs: Long,
        nowEpochMs: Long,
    ): AppResult<Unit> = mutex.withLock {
        val existing = items[operationId]
        if (existing != null) {
            items[operationId] = existing.copy(
                status = PendingOperationStatus.FAILED,
                retryCount = existing.retryCount + 1,
                lastError = error,
                nextRetryAtEpochMs = nextRetryAtEpochMs,
                updatedAtEpochMs = nowEpochMs,
            )
        }
        AppResult.Success(Unit)
    }

    override suspend fun recoverStuckInProgress(nowEpochMs: Long): AppResult<Int> = mutex.withLock {
        var recovered = 0
        items.entries.forEach { (id, op) ->
            if (op.status == PendingOperationStatus.IN_PROGRESS) {
                items[id] = op.copy(status = PendingOperationStatus.PENDING, updatedAtEpochMs = nowEpochMs)
                recovered++
            }
        }
        AppResult.Success(recovered)
    }

    override suspend fun countPending(): AppResult<Int> = mutex.withLock {
        AppResult.Success(items.size)
    }

    override fun observePendingCount(): Flow<Int> = pendingCount.asStateFlow()
}

expect fun createPlatformDatabase(dispatchers: DispatcherProvider): AppDatabaseFoundation
