package com.suyogshejal.shetmitra.core.sync

import kotlin.math.min
import kotlin.math.pow

enum class SyncState {
    SYNCED,
    PENDING_CREATE,
    PENDING_UPDATE,
    PENDING_DELETE,
    FAILED,
    CONFLICT,
}

enum class SyncOperationType {
    CREATE,
    UPDATE,
    DELETE,
}

enum class PendingOperationStatus {
    PENDING,
    IN_PROGRESS,
    FAILED,
}

enum class ConflictResolutionStrategy {
    LAST_WRITE_WINS,
    SERVER_WINS,
    CLIENT_WINS,
    MANUAL_MERGE,
}

/**
 * Reusable synchronization metadata attached to offline-first domain records.
 * Includes family & business ownership identifiers for multi-tenant isolation.
 */
data class SyncMetadata(
    val recordId: String,
    val familyId: String,
    val businessId: String,
    val updatedAtEpochMs: Long,
    val updatedByUserId: String?,
    val version: Long = 1L,
    val syncState: SyncState = SyncState.PENDING_CREATE,
)

/**
 * Durable local mutation queued for background synchronization.
 */
data class PendingOperation(
    val id: String,
    val entityType: String,
    val entityId: String,
    val operationType: SyncOperationType,
    val payloadJson: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long = createdAtEpochMs,
    val nextRetryAtEpochMs: Long = createdAtEpochMs,
    val status: PendingOperationStatus = PendingOperationStatus.PENDING,
    val retryCount: Int = 0,
    val lastError: String? = null,
)

/**
 * Exponential backoff policy for retrying failed sync operations.
 */
data class RetryPolicy(
    val maxAttempts: Int = 5,
    val initialDelayMs: Long = 1_000L,
    val maxDelayMs: Long = 60_000L,
    val multiplier: Double = 2.0,
) {
    fun canRetry(attempt: Int): Boolean = attempt < maxAttempts

    fun nextDelayMs(attempt: Int): Long {
        if (attempt <= 0) return initialDelayMs
        val scaled = initialDelayMs * multiplier.pow(attempt.toDouble())
        return min(maxDelayMs.toDouble(), scaled).toLong()
    }
}
