package com.suyogshejal.shetmitra.core.database

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.suyogshejal.shetmitra.core.common.AppError
import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.sync.PendingOperation
import com.suyogshejal.shetmitra.core.sync.PendingOperationStatus
import com.suyogshejal.shetmitra.core.sync.SyncOperationType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.coroutineContext

private const val TABLE_METADATA = "app_metadata"
private const val TABLE_PENDING_OPS = "pending_operations"

private class ActiveTransactionElement(
    val owner: SqliteDatabaseEngine,
) : CoroutineContext.Element {
    override val key: CoroutineContext.Key<ActiveTransactionElement> = Key
    companion object Key : CoroutineContext.Key<ActiveTransactionElement>
}

/**
 * Shared production SQLite engine powered by AndroidX [BundledSQLiteDriver].
 * Guarantees identical SQLite version, WAL mode, prepared statements, and
 * query planner behavior across Android, iOS, and Desktop JVM.
 */
class SqliteDatabaseEngine(
    val databasePath: String,
    override val config: DatabaseConfig = DatabaseConfig(),
    private val dispatchers: DispatcherProvider,
) : AppDatabaseFoundation {

    private val mutex = Mutex()
    private var connection: SQLiteConnection? = null
    private var initialized = false

    private val _pendingCount = MutableStateFlow(0)
    private val metadataFlows = linkedMapOf<String, MutableStateFlow<String?>>()

    override val farmStore: FarmStore by lazy { SqliteFarmStore(this) }

    private suspend fun ensureConnection(): SQLiteConnection {
        connection?.let { if (initialized) return it }
        val conn = BundledSQLiteDriver().open(databasePath)
        configureAndMigrate(conn)
        connection = conn
        initialized = true
        _pendingCount.value = queryPendingCount(conn)
        return conn
    }

    private fun configureAndMigrate(conn: SQLiteConnection) {
        if (databasePath != ":memory:") {
            conn.execSQL("PRAGMA journal_mode=WAL;")
        }
        conn.execSQL("PRAGMA synchronous=NORMAL;")
        conn.execSQL("PRAGMA foreign_keys=ON;")
        conn.execSQL("PRAGMA busy_timeout=5000;")

        val currentVersion = conn.prepare("PRAGMA user_version;").use { stmt ->
            if (stmt.step()) stmt.getInt(0) else 0
        }

        conn.execSQL("BEGIN IMMEDIATE;")
        try {
            if (currentVersion == 0) {
                createBaseSchema(conn)
                if (config.version > 1) {
                    applyMigrations(conn, fromVersion = 1, toVersion = config.version)
                }
            } else if (currentVersion < config.version) {
                applyMigrations(conn, fromVersion = currentVersion, toVersion = config.version)
            }
            conn.execSQL("PRAGMA user_version = ${config.version};")
            conn.execSQL("COMMIT;")
        } catch (t: Throwable) {
            runCatching { conn.execSQL("ROLLBACK;") }
            throw t
        }
    }

    private fun createBaseSchema(conn: SQLiteConnection) {
        conn.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_METADATA (
                key TEXT PRIMARY KEY NOT NULL,
                value TEXT NOT NULL
            );
            """.trimIndent()
        )
        conn.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_PENDING_OPS (
                id TEXT PRIMARY KEY NOT NULL,
                entity_type TEXT NOT NULL,
                entity_id TEXT NOT NULL,
                operation_type TEXT NOT NULL,
                payload_json TEXT NOT NULL,
                created_at_epoch_ms INTEGER NOT NULL,
                updated_at_epoch_ms INTEGER NOT NULL,
                next_retry_at_epoch_ms INTEGER NOT NULL,
                status TEXT NOT NULL,
                retry_count INTEGER NOT NULL DEFAULT 0,
                last_error TEXT
            );
            """.trimIndent()
        )
        conn.execSQL(
            """
            CREATE INDEX IF NOT EXISTS idx_pending_ops_ready
            ON $TABLE_PENDING_OPS(status, next_retry_at_epoch_ms, created_at_epoch_ms);
            """.trimIndent()
        )
        conn.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS idx_pending_ops_dedup
            ON $TABLE_PENDING_OPS(entity_type, entity_id, operation_type);
            """.trimIndent()
        )
    }

    private fun applyMigrations(conn: SQLiteConnection, fromVersion: Int, toVersion: Int) {
        val plan = MigrationPlanner.plan(fromVersion, toVersion, config.migrations)
        plan.forEach { migration ->
            migration.statements.forEach { sql ->
                conn.execSQL(sql)
            }
        }
    }

    private suspend inline fun <T> withDbLock(crossinline block: suspend () -> T): T {
        val active = coroutineContext[ActiveTransactionElement]
        return if (active?.owner === this) {
            block()
        } else {
            mutex.withLock { block() }
        }
    }

    suspend fun <T> withConnection(block: (SQLiteConnection) -> T): T = withContext(dispatchers.io) {
        withDbLock {
            val conn = ensureConnection()
            block(conn)
        }
    }

    suspend fun currentSchemaVersion(): Int = withConnection { conn ->
        conn.prepare("PRAGMA user_version;").use { stmt ->
            if (stmt.step()) stmt.getInt(0) else 0
        }
    }

    override suspend fun close() {
        withContext(dispatchers.io) {
            mutex.withLock {
                connection?.close()
                connection = null
                initialized = false
            }
        }
    }

    override val transactionRunner: TransactionRunner = object : TransactionRunner {
        override suspend fun <T> runInTransaction(block: suspend () -> T): T = withContext(dispatchers.io) {
            withDbLock {
                val alreadyInTx = coroutineContext[ActiveTransactionElement]?.owner === this@SqliteDatabaseEngine
                val conn = ensureConnection()
                if (alreadyInTx) {
                    return@withDbLock block()
                }
                conn.execSQL("BEGIN IMMEDIATE;")
                try {
                    val result = withContext(ActiveTransactionElement(this@SqliteDatabaseEngine)) {
                        block()
                    }
                    conn.execSQL("COMMIT;")
                    result
                } catch (t: Throwable) {
                    runCatching { conn.execSQL("ROLLBACK;") }
                    throw t
                }
            }
        }
    }

    override val metadataStore: AppMetadataStore = object : AppMetadataStore {
        override suspend fun put(key: String, value: String): AppResult<Unit> = runDb { conn ->
            conn.prepare(
                "INSERT INTO $TABLE_METADATA(key, value) VALUES(?, ?) " +
                    "ON CONFLICT(key) DO UPDATE SET value = excluded.value"
            ).use { stmt ->
                stmt.bindText(1, key)
                stmt.bindText(2, value)
                stmt.step()
            }
            metadataFlows.getOrPut(key) { MutableStateFlow(value) }.value = value
        }

        override suspend fun get(key: String): AppResult<String?> = runDb { conn ->
            queryMetadataValue(conn, key)
        }

        override suspend fun remove(key: String): AppResult<Unit> = runDb { conn ->
            conn.prepare("DELETE FROM $TABLE_METADATA WHERE key = ?").use { stmt ->
                stmt.bindText(1, key)
                stmt.step()
            }
            metadataFlows[key]?.value = null
        }

        override fun observe(key: String): Flow<String?> =
            metadataFlows.getOrPut(key) { MutableStateFlow(null) }.asStateFlow()
    }

    override val pendingOperationStore: PendingOperationStore = object : PendingOperationStore {
        override suspend fun enqueue(operation: PendingOperation): AppResult<Unit> = runDb { conn ->
            conn.prepare(
                """
                INSERT INTO $TABLE_PENDING_OPS(
                    id, entity_type, entity_id, operation_type, payload_json,
                    created_at_epoch_ms, updated_at_epoch_ms, next_retry_at_epoch_ms,
                    status, retry_count, last_error
                ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(entity_type, entity_id, operation_type) DO UPDATE SET
                    id = excluded.id,
                    payload_json = excluded.payload_json,
                    updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                    next_retry_at_epoch_ms = excluded.next_retry_at_epoch_ms,
                    status = excluded.status,
                    retry_count = excluded.retry_count,
                    last_error = excluded.last_error
                """.trimIndent()
            ).use { stmt ->
                stmt.bindText(1, operation.id)
                stmt.bindText(2, operation.entityType)
                stmt.bindText(3, operation.entityId)
                stmt.bindText(4, operation.operationType.name)
                stmt.bindText(5, operation.payloadJson)
                stmt.bindLong(6, operation.createdAtEpochMs)
                stmt.bindLong(7, operation.updatedAtEpochMs)
                stmt.bindLong(8, operation.nextRetryAtEpochMs)
                stmt.bindText(9, operation.status.name)
                stmt.bindInt(10, operation.retryCount)
                if (operation.lastError == null) stmt.bindNull(11) else stmt.bindText(11, operation.lastError)
                stmt.step()
            }
            _pendingCount.value = queryPendingCount(conn)
        }

        override suspend fun getPending(limit: Int): AppResult<List<PendingOperation>> = runDb { conn ->
            val list = mutableListOf<PendingOperation>()
            conn.prepare(
                """
                SELECT id, entity_type, entity_id, operation_type, payload_json,
                       created_at_epoch_ms, updated_at_epoch_ms, next_retry_at_epoch_ms,
                       status, retry_count, last_error
                FROM $TABLE_PENDING_OPS
                ORDER BY created_at_epoch_ms ASC
                LIMIT ?
                """.trimIndent()
            ).use { stmt ->
                stmt.bindInt(1, limit.coerceAtLeast(0))
                while (stmt.step()) {
                    list += readPendingOp(stmt)
                }
            }
            list
        }

        override suspend fun getReadyPending(nowEpochMs: Long, limit: Int): AppResult<List<PendingOperation>> = runDb { conn ->
            val list = mutableListOf<PendingOperation>()
            conn.prepare(
                """
                SELECT id, entity_type, entity_id, operation_type, payload_json,
                       created_at_epoch_ms, updated_at_epoch_ms, next_retry_at_epoch_ms,
                       status, retry_count, last_error
                FROM $TABLE_PENDING_OPS
                WHERE status IN ('PENDING', 'FAILED') AND next_retry_at_epoch_ms <= ?
                ORDER BY created_at_epoch_ms ASC
                LIMIT ?
                """.trimIndent()
            ).use { stmt ->
                stmt.bindLong(1, nowEpochMs)
                stmt.bindInt(2, limit.coerceAtLeast(0))
                while (stmt.step()) {
                    list += readPendingOp(stmt)
                }
            }
            list
        }

        override suspend fun markInProgress(operationId: String, nowEpochMs: Long): AppResult<Unit> = runDb { conn ->
            conn.prepare(
                "UPDATE $TABLE_PENDING_OPS SET status = 'IN_PROGRESS', updated_at_epoch_ms = ? WHERE id = ?"
            ).use { stmt ->
                stmt.bindLong(1, nowEpochMs)
                stmt.bindText(2, operationId)
                stmt.step()
            }
        }

        override suspend fun markCompleted(operationId: String): AppResult<Unit> = runDb { conn ->
            conn.prepare("DELETE FROM $TABLE_PENDING_OPS WHERE id = ?").use { stmt ->
                stmt.bindText(1, operationId)
                stmt.step()
            }
            _pendingCount.value = queryPendingCount(conn)
        }

        override suspend fun recordFailure(
            operationId: String,
            error: String,
            nextRetryAtEpochMs: Long,
            nowEpochMs: Long,
        ): AppResult<Unit> = runDb { conn ->
            conn.prepare(
                """
                UPDATE $TABLE_PENDING_OPS
                SET status = 'FAILED',
                    retry_count = retry_count + 1,
                    last_error = ?,
                    next_retry_at_epoch_ms = ?,
                    updated_at_epoch_ms = ?
                WHERE id = ?
                """.trimIndent()
            ).use { stmt ->
                stmt.bindText(1, error)
                stmt.bindLong(2, nextRetryAtEpochMs)
                stmt.bindLong(3, nowEpochMs)
                stmt.bindText(4, operationId)
                stmt.step()
            }
        }

        override suspend fun recoverStuckInProgress(nowEpochMs: Long): AppResult<Int> = runDb { conn ->
            val count = conn.prepare(
                "SELECT COUNT(*) FROM $TABLE_PENDING_OPS WHERE status = 'IN_PROGRESS'"
            ).use { stmt -> if (stmt.step()) stmt.getInt(0) else 0 }
            conn.prepare(
                "UPDATE $TABLE_PENDING_OPS SET status = 'PENDING', updated_at_epoch_ms = ? WHERE status = 'IN_PROGRESS'"
            ).use { stmt ->
                stmt.bindLong(1, nowEpochMs)
                stmt.step()
            }
            count
        }

        override suspend fun countPending(): AppResult<Int> = runDb { conn ->
            val count = queryPendingCount(conn)
            _pendingCount.value = count
            count
        }

        override fun observePendingCount(): Flow<Int> = _pendingCount.asStateFlow()
    }

    internal suspend fun <T> runDb(block: (SQLiteConnection) -> T): AppResult<T> =
        withContext(dispatchers.io) {
            runCatching {
                withDbLock {
                    val conn = ensureConnection()
                    block(conn)
                }
            }.fold(
                onSuccess = { AppResult.Success(it) },
                onFailure = { AppResult.Error(AppError.Database(it.message), it) },
            )
        }

    private fun queryMetadataValue(conn: SQLiteConnection, key: String): String? {
        return conn.prepare("SELECT value FROM $TABLE_METADATA WHERE key = ?").use { stmt ->
            stmt.bindText(1, key)
            if (stmt.step()) stmt.getText(0) else null
        }
    }

    private fun queryPendingCount(conn: SQLiteConnection): Int {
        return conn.prepare("SELECT COUNT(*) FROM $TABLE_PENDING_OPS").use { stmt ->
            if (stmt.step()) stmt.getInt(0) else 0
        }
    }

    private fun readPendingOp(stmt: androidx.sqlite.SQLiteStatement): PendingOperation {
        return PendingOperation(
            id = stmt.getText(0),
            entityType = stmt.getText(1),
            entityId = stmt.getText(2),
            operationType = SyncOperationType.valueOf(stmt.getText(3)),
            payloadJson = stmt.getText(4),
            createdAtEpochMs = stmt.getLong(5),
            updatedAtEpochMs = stmt.getLong(6),
            nextRetryAtEpochMs = stmt.getLong(7),
            status = PendingOperationStatus.valueOf(stmt.getText(8)),
            retryCount = stmt.getInt(9),
            lastError = if (stmt.isNull(10)) null else stmt.getText(10),
        )
    }
}
