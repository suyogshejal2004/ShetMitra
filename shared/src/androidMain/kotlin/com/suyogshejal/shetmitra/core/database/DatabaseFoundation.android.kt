package com.suyogshejal.shetmitra.core.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.suyogshejal.shetmitra.core.common.AppError
import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.sync.PendingOperation
import com.suyogshejal.shetmitra.core.sync.SyncOperationType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

private const val TABLE_PENDING_OPS = "pending_operations"

private class ShetkariMitraSqliteHelper(
    context: Context,
    config: DatabaseConfig,
) : SQLiteOpenHelper(context.applicationContext, config.name, null, config.version) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.enableWriteAheadLogging()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_PENDING_OPS (
                id TEXT PRIMARY KEY NOT NULL,
                entity_type TEXT NOT NULL,
                entity_id TEXT NOT NULL,
                operation_type TEXT NOT NULL,
                payload_json TEXT NOT NULL,
                created_at_epoch_ms INTEGER NOT NULL,
                retry_count INTEGER NOT NULL DEFAULT 0,
                last_error TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS idx_pending_ops_created ON $TABLE_PENDING_OPS(created_at_epoch_ms)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Ordered schema migrations will be applied here as versions advance.
    }
}

private class AndroidTransactionRunner(
    private val helper: SQLiteOpenHelper,
    private val dispatchers: DispatcherProvider,
) : TransactionRunner {
    override suspend fun <T> runInTransaction(block: suspend () -> T): T = withContext(dispatchers.io) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            val result = block()
            db.setTransactionSuccessful()
            result
        } finally {
            db.endTransaction()
        }
    }
}

private class AndroidPendingOperationStore(
    private val helper: SQLiteOpenHelper,
    private val dispatchers: DispatcherProvider,
) : PendingOperationStore {

    private val pendingCount = MutableStateFlow(0)

    override suspend fun enqueue(operation: PendingOperation): AppResult<Unit> = withContext(dispatchers.io) {
        runCatching {
            val values = ContentValues().apply {
                put("id", operation.id)
                put("entity_type", operation.entityType)
                put("entity_id", operation.entityId)
                put("operation_type", operation.operationType.name)
                put("payload_json", operation.payloadJson)
                put("created_at_epoch_ms", operation.createdAtEpochMs)
                put("retry_count", operation.retryCount)
                put("last_error", operation.lastError)
            }
            helper.writableDatabase.insertWithOnConflict(
                TABLE_PENDING_OPS,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE,
            )
            pendingCount.value = queryCount()
            AppResult.Success(Unit)
        }.getOrElse { AppResult.Error(AppError.Database(it.message), it) }
    }

    override suspend fun getPending(limit: Int): AppResult<List<PendingOperation>> = withContext(dispatchers.io) {
        runCatching {
            val results = mutableListOf<PendingOperation>()
            helper.readableDatabase.rawQuery(
                "SELECT id, entity_type, entity_id, operation_type, payload_json, created_at_epoch_ms, retry_count, last_error " +
                    "FROM $TABLE_PENDING_OPS ORDER BY created_at_epoch_ms ASC LIMIT ?",
                arrayOf(limit.coerceAtLeast(0).toString()),
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    results += PendingOperation(
                        id = cursor.getString(0),
                        entityType = cursor.getString(1),
                        entityId = cursor.getString(2),
                        operationType = SyncOperationType.valueOf(cursor.getString(3)),
                        payloadJson = cursor.getString(4),
                        createdAtEpochMs = cursor.getLong(5),
                        retryCount = cursor.getInt(6),
                        lastError = if (cursor.isNull(7)) null else cursor.getString(7),
                    )
                }
            }
            AppResult.Success(results)
        }.getOrElse { AppResult.Error(AppError.Database(it.message), it) }
    }

    override suspend fun markCompleted(operationId: String): AppResult<Unit> = withContext(dispatchers.io) {
        runCatching {
            helper.writableDatabase.delete(TABLE_PENDING_OPS, "id = ?", arrayOf(operationId))
            pendingCount.value = queryCount()
            AppResult.Success(Unit)
        }.getOrElse { AppResult.Error(AppError.Database(it.message), it) }
    }

    override suspend fun recordFailure(operationId: String, error: String): AppResult<Unit> = withContext(dispatchers.io) {
        runCatching {
            helper.writableDatabase.execSQL(
                "UPDATE $TABLE_PENDING_OPS SET retry_count = retry_count + 1, last_error = ? WHERE id = ?",
                arrayOf<Any>(error, operationId),
            )
            AppResult.Success(Unit)
        }.getOrElse { AppResult.Error(AppError.Database(it.message), it) }
    }

    override suspend fun countPending(): AppResult<Int> = withContext(dispatchers.io) {
        runCatching {
            val count = queryCount()
            pendingCount.value = count
            AppResult.Success(count)
        }.getOrElse { AppResult.Error(AppError.Database(it.message), it) }
    }

    override fun observePendingCount(): Flow<Int> = pendingCount.asStateFlow()

    private fun queryCount(): Int {
        helper.readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_PENDING_OPS", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }
}

fun createAndroidDatabase(
    context: Context,
    dispatchers: DispatcherProvider,
    config: DatabaseConfig = DatabaseConfig(),
): AppDatabaseFoundation {
    val helper = ShetkariMitraSqliteHelper(context, config)
    return object : AppDatabaseFoundation {
        override val config: DatabaseConfig = config
        override val transactionRunner: TransactionRunner = AndroidTransactionRunner(helper, dispatchers)
        override val pendingOperationStore: PendingOperationStore = AndroidPendingOperationStore(helper, dispatchers)
    }
}

actual fun createPlatformDatabase(dispatchers: DispatcherProvider): AppDatabaseFoundation =
    object : AppDatabaseFoundation {
        override val config: DatabaseConfig = DatabaseConfig()
        override val transactionRunner: TransactionRunner = MutexTransactionRunner()
        override val pendingOperationStore: PendingOperationStore = InMemoryPendingOperationStore()
    }
