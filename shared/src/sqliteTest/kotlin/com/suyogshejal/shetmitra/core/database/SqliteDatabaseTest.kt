package com.suyogshejal.shetmitra.core.database

import androidx.sqlite.execSQL
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.sync.PendingOperation
import com.suyogshejal.shetmitra.core.sync.PendingOperationStatus
import com.suyogshejal.shetmitra.core.sync.SyncOperationType
import com.suyogshejal.shetmitra.features.farm.domain.ApplicationMethod
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.CropEstablishment
import com.suyogshejal.shetmitra.features.farm.domain.CropProgressPhoto
import com.suyogshejal.shetmitra.features.farm.domain.CropStage
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.CycleKind
import com.suyogshejal.shetmitra.features.farm.domain.Farm
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecord
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecordType
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityUnit
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerSession
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerType
import com.suyogshejal.shetmitra.features.farm.domain.LandPlot
import com.suyogshejal.shetmitra.features.farm.domain.LifecycleStrategy
import com.suyogshejal.shetmitra.features.farm.domain.PhotoCategory
import com.suyogshejal.shetmitra.features.farm.domain.ProductionCycle
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.TimeSource

private class DbTestDispatchers : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Unconfined
    override val io: CoroutineDispatcher = Dispatchers.Unconfined
    override val default: CoroutineDispatcher = Dispatchers.Unconfined
}

class SqliteDatabaseTest {

    private fun tempDbPath(tag: String): String {
        val rand = Random.nextInt(100_000, 999_999)
        return "/tmp/shetmitra_${tag}_$rand.db"
    }

    @Test
    fun persistsMetadataAndPendingOperationsAcrossDatabaseRestart() = runBlocking {
        val path = tempDbPath("restart")
        val dispatchers = DbTestDispatchers()

        val engine1 = SqliteDatabaseEngine(path, DatabaseConfig(version = 1), dispatchers)
        engine1.metadataStore.put("family_id", "fam_001")
        engine1.pendingOperationStore.enqueue(
            PendingOperation(
                id = "op-1",
                entityType = "dairy_record",
                entityId = "rec-101",
                operationType = SyncOperationType.CREATE,
                payloadJson = """{"liters":12.5}""",
                createdAtEpochMs = 1000L,
                updatedAtEpochMs = 1000L,
                nextRetryAtEpochMs = 1000L,
            )
        )
        engine1.pendingOperationStore.recordFailure("op-1", "network_timeout", nextRetryAtEpochMs = 5000L, nowEpochMs = 2000L)
        engine1.close()

        // Reopen database from the same file path (simulates app restart)
        val engine2 = SqliteDatabaseEngine(path, DatabaseConfig(version = 1), dispatchers)
        assertEquals("fam_001", engine2.metadataStore.get("family_id").getOrNull())
        val pending = engine2.pendingOperationStore.getPending().getOrNull().orEmpty()
        assertEquals(1, pending.size)
        assertEquals(PendingOperationStatus.FAILED, pending.first().status)
        assertEquals(1, pending.first().retryCount)
        assertEquals(5000L, pending.first().nextRetryAtEpochMs)
        assertEquals("network_timeout", pending.first().lastError)
        engine2.close()
    }

    @Test
    fun executesOrderedMigrationsAndPersistsNewSchemaVersion() = runBlocking {
        val path = tempDbPath("migrate")
        val dispatchers = DbTestDispatchers()

        val engineV1 = SqliteDatabaseEngine(path, DatabaseConfig(version = 1), dispatchers)
        assertEquals(1, engineV1.currentSchemaVersion())
        engineV1.metadataStore.put("pre_upgrade", "kept")
        engineV1.close()

        val migrations = listOf(
            SqlSchemaMigration(
                fromVersion = 1,
                toVersion = 2,
                statements = listOf("ALTER TABLE app_metadata ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0;"),
            ),
            SqlSchemaMigration(
                fromVersion = 2,
                toVersion = 3,
                statements = listOf("CREATE INDEX IF NOT EXISTS idx_meta_updated ON app_metadata(updated_at);"),
            ),
        )
        val engineV3 = SqliteDatabaseEngine(
            path,
            DatabaseConfig(version = 3, migrations = migrations),
            dispatchers,
        )
        assertEquals(3, engineV3.currentSchemaVersion())
        assertEquals("kept", engineV3.metadataStore.get("pre_upgrade").getOrNull())
        engineV3.close()
    }

    @Test
    fun handlesDeduplicationRetrySchedulingRecoveryAndTransactionRollback() = runBlocking {
        val path = tempDbPath("tx")
        val dispatchers = DbTestDispatchers()
        val engine = SqliteDatabaseEngine(path, DatabaseConfig(version = 1), dispatchers)

        // Duplicate (entityType, entityId, operationType) updates existing row rather than duplicating
        engine.pendingOperationStore.enqueue(
            PendingOperation("op-a", "crop", "c-1", SyncOperationType.UPDATE, """{"v":1}""", 100L)
        )
        engine.pendingOperationStore.enqueue(
            PendingOperation("op-b", "crop", "c-1", SyncOperationType.UPDATE, """{"v":2}""", 200L)
        )
        assertEquals(1, engine.pendingOperationStore.countPending().getOrNull())

        // Mark in-progress and simulate crash recovery
        engine.pendingOperationStore.markInProgress("op-b", nowEpochMs = 300L)
        assertEquals(0, engine.pendingOperationStore.getReadyPending(nowEpochMs = 400L).getOrNull()?.size)
        assertEquals(1, engine.pendingOperationStore.recoverStuckInProgress(nowEpochMs = 500L).getOrNull())
        assertEquals(1, engine.pendingOperationStore.getReadyPending(nowEpochMs = 500L).getOrNull()?.size)

        // Transaction rollback test
        assertFailsWith<IllegalStateException> {
            engine.transactionRunner.runInTransaction {
                engine.withConnection { conn ->
                    conn.execSQL("INSERT INTO app_metadata(key, value) VALUES('rollback_test', 'bad');")
                }
                error("Simulated failure")
            }
        }
        assertEquals(null, engine.metadataStore.get("rollback_test").getOrNull())
        engine.close()
    }

    @Test
    fun benchmarkMultiScaleDatasetsAndVerifyExplainQueryPlan() = runBlocking {
        val path = tempDbPath("bench")
        val dispatchers = DbTestDispatchers()
        val engine = SqliteDatabaseEngine(path, DatabaseConfig(version = 1), dispatchers)

        engine.withConnection { conn ->
            conn.execSQL(
                """
                CREATE TABLE IF NOT EXISTS ledger_records (
                    id INTEGER PRIMARY KEY NOT NULL,
                    family_id TEXT NOT NULL,
                    farm_id TEXT NOT NULL,
                    business_type TEXT NOT NULL,
                    occurred_at_epoch_ms INTEGER NOT NULL,
                    amount REAL NOT NULL,
                    sync_state TEXT NOT NULL
                );
                """.trimIndent()
            )
            conn.execSQL(
                """
                CREATE INDEX IF NOT EXISTS idx_ledger_family_biz_date
                ON ledger_records(family_id, business_type, occurred_at_epoch_ms);
                """.trimIndent()
            )
            conn.execSQL(
                """
                CREATE INDEX IF NOT EXISTS idx_ledger_farm_date
                ON ledger_records(farm_id, occurred_at_epoch_ms);
                """.trimIndent()
            )
        }

        // Verify EXPLAIN QUERY PLAN uses index (no full-table scan)
        val queryPlan = engine.withConnection { conn ->
            conn.prepare(
                "EXPLAIN QUERY PLAN SELECT id, amount FROM ledger_records " +
                    "WHERE family_id = ? AND business_type = ? AND occurred_at_epoch_ms BETWEEN ? AND ? " +
                    "ORDER BY occurred_at_epoch_ms DESC LIMIT 50"
            ).use { stmt ->
                stmt.bindText(1, "fam_1")
                stmt.bindText(2, "DAIRY")
                stmt.bindLong(3, 1_000L)
                stmt.bindLong(4, 9_000L)
                buildString {
                    while (stmt.step()) {
                        append(stmt.getText(3)).append(" | ")
                    }
                }
            }
        }
        println("BENCHMARK EXPLAIN QUERY PLAN: $queryPlan")
        assertTrue(queryPlan.contains("USING INDEX", ignoreCase = true), "Expected index usage, got: $queryPlan")

        // Run progressive scale benchmarks: 10k, 100k, 500k, 1M cumulative records
        val targets = listOf(10_000, 100_000, 500_000, 1_000_000)
        var currentCount = 0
        val clock = TimeSource.Monotonic

        for (target in targets) {
            val toInsert = target - currentCount
            val tInsert = clock.markNow()
            engine.withConnection { conn ->
                conn.execSQL("BEGIN IMMEDIATE;")
                conn.prepare(
                    "INSERT INTO ledger_records(id, family_id, farm_id, business_type, occurred_at_epoch_ms, amount, sync_state) " +
                        "VALUES(?, ?, ?, ?, ?, ?, ?)"
                ).use { stmt ->
                    for (i in (currentCount + 1)..target) {
                        val fam = "fam_${i % 10}"
                        val farm = "farm_${i % 25}"
                        val biz = when (i % 3) {
                            0 -> "AGRICULTURE"
                            1 -> "DAIRY"
                            else -> "GOAT_SHEEP"
                        }
                        stmt.bindInt(1, i)
                        stmt.bindText(2, fam)
                        stmt.bindText(3, farm)
                        stmt.bindText(4, biz)
                        stmt.bindLong(5, i.toLong() * 1000L)
                        stmt.bindDouble(6, (i % 500) + 10.5)
                        stmt.bindText(7, "SYNCED")
                        stmt.step()
                        stmt.reset()
                    }
                }
                conn.execSQL("COMMIT;")
            }
            val insertMs = tInsert.elapsedNow().inWholeMilliseconds
            currentCount = target

            // Filtered family + business + date-range + paginated query
            val tFiltered = clock.markNow()
            val pageRows = engine.withConnection { conn ->
                conn.prepare(
                    "SELECT id, amount FROM ledger_records " +
                        "WHERE family_id = ? AND business_type = ? AND occurred_at_epoch_ms BETWEEN ? AND ? " +
                        "ORDER BY occurred_at_epoch_ms DESC LIMIT 50"
                ).use { stmt ->
                    stmt.bindText(1, "fam_1")
                    stmt.bindText(2, "DAIRY")
                    stmt.bindLong(3, 1_000_000L)
                    stmt.bindLong(4, (target.toLong() * 1000L))
                    var rows = 0
                    while (stmt.step()) rows++
                    rows
                }
            }
            val filteredMs = tFiltered.elapsedNow().inWholeMilliseconds
            assertTrue(pageRows > 0)

            // Aggregation query
            val tAgg = clock.markNow()
            val aggCount = engine.withConnection { conn ->
                conn.prepare(
                    "SELECT COUNT(*), SUM(amount) FROM ledger_records WHERE farm_id = ? AND occurred_at_epoch_ms >= ?"
                ).use { stmt ->
                    stmt.bindText(1, "farm_5")
                    stmt.bindLong(2, (target.toLong() * 500L))
                    if (stmt.step()) stmt.getInt(0) else 0
                }
            }
            val aggMs = tAgg.elapsedNow().inWholeMilliseconds
            assertTrue(aggCount > 0)

            // Indexed update
            val tUpdate = clock.markNow()
            engine.withConnection { conn ->
                conn.prepare("UPDATE ledger_records SET sync_state = 'PENDING_UPDATE' WHERE id = ?").use { stmt ->
                    stmt.bindInt(1, target - 1)
                    stmt.step()
                }
            }
            val updateMs = tUpdate.elapsedNow().inWholeMilliseconds

            println("BENCHMARK scale=$target | insertBatch(${toInsert})=${insertMs}ms | filteredPage=${filteredMs}ms | farmAgg=${aggMs}ms | indexedUpdate=${updateMs}ms")
        }

        // Reopen DB and verify 1,000,000 records persisted
        engine.close()
        val tReopen = clock.markNow()
        val reopened = SqliteDatabaseEngine(path, DatabaseConfig(version = 1), dispatchers)
        val total = reopened.withConnection { conn ->
            conn.prepare("SELECT COUNT(*) FROM ledger_records").use { stmt ->
                if (stmt.step()) stmt.getInt(0) else 0
            }
        }
        val reopenMs = tReopen.elapsedNow().inWholeMilliseconds
        assertEquals(1_000_000, total)
        println("BENCHMARK reopen_1M_count=${reopenMs}ms | total=$total")
        reopened.close()
    }

    @Test
    fun migratesV1ToV2AndPersistsFarmHierarchyAcrossRestart() = runBlocking {
        val path = tempDbPath("farm_v2")
        val dispatchers = DbTestDispatchers()

        val v1 = SqliteDatabaseEngine(path, DatabaseConfig(version = 1), dispatchers)
        v1.metadataStore.put("legacy_key", "preserved")
        v1.close()

        val v2 = SqliteDatabaseEngine(path, DatabaseConfig(version = 5, migrations = DEFAULT_DATABASE_MIGRATIONS), dispatchers)
        assertEquals(5, v2.currentSchemaVersion())
        assertEquals("preserved", v2.metadataStore.get("legacy_key").getOrNull())

        v2.farmStore.upsertFarm(
            Farm("f1", "u1", "Green Acres", "Baramati", totalArea = 8.0, areaUnit = AreaUnit.ACRE, createdAtEpochMs = 100L, updatedAtEpochMs = 100L),
        )
        v2.farmStore.upsertPlot(
            LandPlot("p1", "f1", "East Plot", area = 3.0, areaUnit = AreaUnit.ACRE, createdAtEpochMs = 110L, updatedAtEpochMs = 110L),
        )
        v2.farmStore.upsertEstablishment(
            CropEstablishment(
                id = "e1",
                farmId = "f1",
                plotId = "p1",
                cropType = CropType.POMEGRANATE,
                cropCatalogId = "pomegranate",
                cropName = "Pomegranate",
                variety = "Bhagwa",
                cultivationArea = 3.0,
                areaUnit = AreaUnit.ACRE,
                plantedAtEpochMs = 120L,
                lifecycleStrategy = LifecycleStrategy.BAHAR_CONTINUOUS,
                createdAtEpochMs = 120L,
                updatedAtEpochMs = 120L,
            ),
        )
        v2.farmStore.upsertCycle(
            ProductionCycle("c1", "e1", null, CycleKind.BAHAR, 1, "Bahar 1", 130L, createdAtEpochMs = 130L, updatedAtEpochMs = 130L),
        )
        v2.farmStore.insertRecord(
            FarmRecord("r1", "e1", "c1", "p1", FarmRecordType.SPRAY, "Copper Spray", occurredAtEpochMs = 140L, amount = 1200.0, createdAtEpochMs = 140L, updatedAtEpochMs = 140L),
        )
        v2.farmStore.upsertProgressPhoto(
            CropProgressPhoto("ph1", "e1", "c1", "p1", "/tmp/p1.jpg", 150L, CropStage.FLOWERING, PhotoCategory.FLOWERING, "Stage 1", createdAtEpochMs = 150L, updatedAtEpochMs = 150L),
        )
        v2.farmStore.upsertFertilizerSession(
            FertilizerSession(
                id = "fs1",
                establishmentId = "e1",
                cycleId = "c1",
                plotId = "p1",
                appliedAtEpochMs = 160L,
                appliedArea = 3.0,
                areaUnit = AreaUnit.ACRE,
                applicationMethod = ApplicationMethod.DRIP_FERTIGATION,
                products = listOf(
                    FertilizerProductEntry(
                        id = "fp1",
                        sessionId = "fs1",
                        productName = "Urea",
                        fertilizerType = FertilizerType.CHEMICAL,
                        brand = "",
                        quantity = 2.0,
                        quantityUnit = FertilizerQuantityUnit.BAG,
                        bagWeightKg = 50.0,
                        productCost = 600.0,
                        photoUri = "/tmp/urea.jpg",
                    ),
                ),
                totalExpense = 600.0,
                createdAtEpochMs = 160L,
                updatedAtEpochMs = 160L,
            ),
        )
        v2.close()

        val reopened = SqliteDatabaseEngine(path, DatabaseConfig(version = 5, migrations = DEFAULT_DATABASE_MIGRATIONS), dispatchers)
        assertEquals(1, reopened.farmStore.observeFarms(false).first().size)
        assertEquals(1, reopened.farmStore.observePlots("f1").first().size)
        assertEquals(1, reopened.farmStore.observeEstablishments("f1").first().size)
        assertEquals(1, reopened.farmStore.observeCycles("e1").first().size)
        assertEquals(1200.0, reopened.farmStore.observeRecords("c1").first().first().amount)
        assertEquals(1, reopened.farmStore.observeProgressPhotos("c1").first().size)
        val fertProducts = reopened.farmStore.observeFertilizerSessions("c1").first().first().products
        assertEquals(1, fertProducts.size)
        assertEquals(FertilizerQuantityUnit.BAG, fertProducts.first().quantityUnit)
        assertEquals(50.0, fertProducts.first().bagWeightKg)
        assertEquals("/tmp/urea.jpg", fertProducts.first().photoUri)

        // Edit existing fertilizer session: update bag size, add second product, multi-photo, and verify persistence after reopen
        val updatedSession = FertilizerSession(
            id = "fs1",
            establishmentId = "e1",
            cycleId = "c1",
            plotId = "p1",
            appliedAtEpochMs = 175L,
            appliedArea = 4.0,
            areaUnit = AreaUnit.ACRE,
            applicationMethod = ApplicationMethod.SOIL,
            notes = "Updated dose",
            productCostTotal = 1600.0,
            labourCost = 350.0,
            otherCost = null,
            totalExpense = 1950.0,
            photoUri = "/tmp/app1.webp\n/tmp/app2.webp",
            products = listOf(
                FertilizerProductEntry(
                    id = "fp_fs1_0",
                    sessionId = "fs1",
                    productName = "Urea",
                    fertilizerType = FertilizerType.CHEMICAL,
                    brand = "",
                    quantity = 3.0,
                    quantityUnit = FertilizerQuantityUnit.BAG,
                    bagWeightKg = 50.0,
                    productCost = 900.0,
                    photoUri = "/tmp/urea2.webp",
                ),
                FertilizerProductEntry(
                    id = "fp_fs1_1",
                    sessionId = "fs1",
                    productName = "DAP",
                    fertilizerType = FertilizerType.CHEMICAL,
                    brand = "",
                    quantity = 1.0,
                    quantityUnit = FertilizerQuantityUnit.BAG,
                    bagWeightKg = 45.0,
                    productCost = 700.0,
                ),
            ),
            createdAtEpochMs = 160L,
            updatedAtEpochMs = 200L,
        )
        reopened.farmStore.upsertFertilizerSession(updatedSession)
        reopened.farmStore.upsertRecordBySourceSession(
            FarmRecord(
                id = "rec_fert_fs1",
                establishmentId = "e1",
                cycleId = "c1",
                plotId = "p1",
                recordType = FarmRecordType.FERTILIZER,
                title = "Urea, DAP",
                notes = "Updated dose",
                occurredAtEpochMs = 175L,
                amount = 1950.0,
                sourceSessionId = "fs1",
                photoUri = updatedSession.photoUri,
                createdAtEpochMs = 160L,
                updatedAtEpochMs = 200L,
            ),
        )
        reopened.close()

        val reopenedAfterEdit = SqliteDatabaseEngine(path, DatabaseConfig(version = 5, migrations = DEFAULT_DATABASE_MIGRATIONS), dispatchers)
        val sessionsAfterEdit = reopenedAfterEdit.farmStore.observeFertilizerSessions("c1").first()
        assertEquals(1, sessionsAfterEdit.size)
        val edited = sessionsAfterEdit.first()
        assertEquals(4.0, edited.appliedArea)
        assertEquals(ApplicationMethod.SOIL, edited.applicationMethod)
        assertEquals(1950.0, edited.totalExpense)
        assertEquals("Updated dose", edited.notes)
        assertEquals(listOf("/tmp/app1.webp", "/tmp/app2.webp"), edited.photoUris)
        assertEquals(2, edited.products.size)
        assertEquals(45.0, edited.products[1].bagWeightKg)
        val fertRecords = reopenedAfterEdit.farmStore.observeRecords("c1").first().filter { it.sourceSessionId == "fs1" }
        assertEquals(1, fertRecords.size)
        assertEquals(1950.0, fertRecords.first().amount)
        reopenedAfterEdit.close()
        Unit
    }
}
