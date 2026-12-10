package com.suyogshejal.shetmitra.core.data

import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.core.database.AppDatabaseFoundation
import com.suyogshejal.shetmitra.core.sync.PendingOperation
import com.suyogshejal.shetmitra.core.sync.SyncOperationType
import kotlinx.coroutines.flow.Flow

/**
 * Infrastructure repository demonstrating offline-first local persistence,
 * Flow observation, and transactional pending-operation queuing.
 */
class AppMetadataRepository(
    private val database: AppDatabaseFoundation,
) {
    fun observeValue(key: String): Flow<String?> =
        database.metadataStore.observe(key)

    suspend fun getValue(key: String): AppResult<String?> =
        database.metadataStore.get(key)

    suspend fun saveValue(
        key: String,
        value: String,
        queueForSync: Boolean = false,
        timestampEpochMs: Long = 0L,
    ): AppResult<Unit> = database.transactionRunner.runInTransaction {
        val writeResult = database.metadataStore.put(key, value)
        if (writeResult.isError || !queueForSync) {
            return@runInTransaction writeResult
        }
        database.pendingOperationStore.enqueue(
            PendingOperation(
                id = "meta:$key:$timestampEpochMs",
                entityType = "app_metadata",
                entityId = key,
                operationType = SyncOperationType.UPDATE,
                payloadJson = value,
                createdAtEpochMs = timestampEpochMs,
            )
        )
    }
}
