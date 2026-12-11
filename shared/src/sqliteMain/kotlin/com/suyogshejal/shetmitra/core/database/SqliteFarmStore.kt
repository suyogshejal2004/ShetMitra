package com.suyogshejal.shetmitra.core.database

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.CropEstablishment
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.CycleKind
import com.suyogshejal.shetmitra.features.farm.domain.CycleStatus
import com.suyogshejal.shetmitra.features.farm.domain.EstablishmentStatus
import com.suyogshejal.shetmitra.features.farm.domain.Farm
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecord
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecordType
import com.suyogshejal.shetmitra.features.farm.domain.LandPlot
import com.suyogshejal.shetmitra.features.farm.domain.LifecycleStrategy
import com.suyogshejal.shetmitra.features.farm.domain.ProductionCycle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.mapLatest

class SqliteFarmStore(
    private val engine: SqliteDatabaseEngine,
) : FarmStore {

    private val farmsTick = MutableStateFlow(0L)
    private val plotsTick = MutableStateFlow(0L)
    private val estTick = MutableStateFlow(0L)
    private val cyclesTick = MutableStateFlow(0L)
    private val recordsTick = MutableStateFlow(0L)

    override fun observeFarms(includeArchived: Boolean): Flow<List<Farm>> =
        farmsTick.mapLatest {
            engine.withConnection { conn -> queryFarms(conn, includeArchived) }
        }

    override suspend fun upsertFarm(farm: Farm): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO farms(
                id, owner_uid, name, location, latitude, longitude, total_area, area_unit,
                notes, is_archived, created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name = excluded.name,
                location = excluded.location,
                latitude = excluded.latitude,
                longitude = excluded.longitude,
                total_area = excluded.total_area,
                area_unit = excluded.area_unit,
                notes = excluded.notes,
                is_archived = excluded.is_archived,
                updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                version = version + 1,
                sync_state = 'PENDING_UPDATE'
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, farm.id)
            stmt.bindNullableText(2, farm.ownerUid)
            stmt.bindText(3, farm.name)
            stmt.bindText(4, farm.location)
            stmt.bindNullableDouble(5, farm.latitude)
            stmt.bindNullableDouble(6, farm.longitude)
            stmt.bindDouble(7, farm.totalArea)
            stmt.bindText(8, farm.areaUnit.name)
            stmt.bindText(9, farm.notes)
            stmt.bindInt(10, if (farm.isArchived) 1 else 0)
            stmt.bindLong(11, farm.createdAtEpochMs)
            stmt.bindLong(12, farm.updatedAtEpochMs)
            stmt.step()
        }
        farmsTick.value++
    }

    override suspend fun setFarmArchived(farmId: String, archived: Boolean, updatedAtEpochMs: Long): AppResult<Unit> =
        engine.runDb { conn ->
            conn.prepare(
                "UPDATE farms SET is_archived = ?, updated_at_epoch_ms = ?, version = version + 1, sync_state = 'PENDING_UPDATE' WHERE id = ?"
            ).use { stmt ->
                stmt.bindInt(1, if (archived) 1 else 0)
                stmt.bindLong(2, updatedAtEpochMs)
                stmt.bindText(3, farmId)
                stmt.step()
            }
            farmsTick.value++
        }

    override fun observePlots(farmId: String): Flow<List<LandPlot>> =
        plotsTick.mapLatest {
            engine.withConnection { conn -> queryPlots(conn, farmId) }
        }

    override suspend fun upsertPlot(plot: LandPlot): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO land_plots(
                id, farm_id, name, area, area_unit, soil_type, notes, is_archived,
                created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name = excluded.name,
                area = excluded.area,
                area_unit = excluded.area_unit,
                soil_type = excluded.soil_type,
                notes = excluded.notes,
                is_archived = excluded.is_archived,
                updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                version = version + 1,
                sync_state = 'PENDING_UPDATE'
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, plot.id)
            stmt.bindText(2, plot.farmId)
            stmt.bindText(3, plot.name)
            stmt.bindDouble(4, plot.area)
            stmt.bindText(5, plot.areaUnit.name)
            stmt.bindText(6, plot.soilType)
            stmt.bindText(7, plot.notes)
            stmt.bindInt(8, if (plot.isArchived) 1 else 0)
            stmt.bindLong(9, plot.createdAtEpochMs)
            stmt.bindLong(10, plot.updatedAtEpochMs)
            stmt.step()
        }
        plotsTick.value++
    }

    override fun observeEstablishments(farmId: String): Flow<List<CropEstablishment>> =
        estTick.mapLatest {
            engine.withConnection { conn -> queryEstablishments(conn, farmId) }
        }

    override suspend fun upsertEstablishment(establishment: CropEstablishment): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO crop_establishments(
                id, farm_id, plot_id, crop_type, crop_catalog_id, crop_name, variety, cultivation_area, area_unit,
                planted_at_epoch_ms, lifecycle_strategy, status, notes, created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                crop_catalog_id = excluded.crop_catalog_id,
                crop_name = excluded.crop_name,
                variety = excluded.variety,
                cultivation_area = excluded.cultivation_area,
                area_unit = excluded.area_unit,
                status = excluded.status,
                notes = excluded.notes,
                updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                version = version + 1,
                sync_state = 'PENDING_UPDATE'
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, establishment.id)
            stmt.bindText(2, establishment.farmId)
            stmt.bindText(3, establishment.plotId)
            stmt.bindText(4, establishment.cropType.name)
            stmt.bindText(5, establishment.cropCatalogId)
            stmt.bindText(6, establishment.cropName)
            stmt.bindText(7, establishment.variety)
            stmt.bindDouble(8, establishment.cultivationArea)
            stmt.bindText(9, establishment.areaUnit.name)
            stmt.bindLong(10, establishment.plantedAtEpochMs)
            stmt.bindText(11, establishment.lifecycleStrategy.name)
            stmt.bindText(12, establishment.status.name)
            stmt.bindText(13, establishment.notes)
            stmt.bindLong(14, establishment.createdAtEpochMs)
            stmt.bindLong(15, establishment.updatedAtEpochMs)
            stmt.step()
        }
        estTick.value++
    }

    override suspend fun updateEstablishmentStatus(
        establishmentId: String,
        status: EstablishmentStatus,
        updatedAtEpochMs: Long,
    ): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            "UPDATE crop_establishments SET status = ?, updated_at_epoch_ms = ?, version = version + 1, sync_state = 'PENDING_UPDATE' WHERE id = ?"
        ).use { stmt ->
            stmt.bindText(1, status.name)
            stmt.bindLong(2, updatedAtEpochMs)
            stmt.bindText(3, establishmentId)
            stmt.step()
        }
        estTick.value++
    }

    override fun observeCycles(establishmentId: String): Flow<List<ProductionCycle>> =
        cyclesTick.mapLatest {
            engine.withConnection { conn -> queryCycles(conn, establishmentId) }
        }

    override suspend fun upsertCycle(cycle: ProductionCycle): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO production_cycles(
                id, establishment_id, parent_cycle_id, cycle_kind, cycle_number, title,
                started_at_epoch_ms, ended_at_epoch_ms, status, notes, created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                title = excluded.title,
                ended_at_epoch_ms = excluded.ended_at_epoch_ms,
                status = excluded.status,
                notes = excluded.notes,
                updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                version = version + 1,
                sync_state = 'PENDING_UPDATE'
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, cycle.id)
            stmt.bindText(2, cycle.establishmentId)
            stmt.bindNullableText(3, cycle.parentCycleId)
            stmt.bindText(4, cycle.cycleKind.name)
            stmt.bindInt(5, cycle.cycleNumber)
            stmt.bindText(6, cycle.title)
            stmt.bindLong(7, cycle.startedAtEpochMs)
            stmt.bindNullableLong(8, cycle.endedAtEpochMs)
            stmt.bindText(9, cycle.status.name)
            stmt.bindText(10, cycle.notes)
            stmt.bindLong(11, cycle.createdAtEpochMs)
            stmt.bindLong(12, cycle.updatedAtEpochMs)
            stmt.step()
        }
        cyclesTick.value++
    }

    override suspend fun updateCycleStatus(
        cycleId: String,
        status: CycleStatus,
        endedAtEpochMs: Long?,
        updatedAtEpochMs: Long,
    ): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            "UPDATE production_cycles SET status = ?, ended_at_epoch_ms = ?, updated_at_epoch_ms = ?, version = version + 1, sync_state = 'PENDING_UPDATE' WHERE id = ?"
        ).use { stmt ->
            stmt.bindText(1, status.name)
            stmt.bindNullableLong(2, endedAtEpochMs)
            stmt.bindLong(3, updatedAtEpochMs)
            stmt.bindText(4, cycleId)
            stmt.step()
        }
        cyclesTick.value++
    }

    override fun observeRecords(cycleId: String): Flow<List<FarmRecord>> =
        recordsTick.mapLatest {
            engine.withConnection { conn -> queryRecords(conn, cycleId) }
        }

    override suspend fun getRecordsForCycles(cycleIds: List<String>): AppResult<Map<String, List<FarmRecord>>> =
        engine.runDb { conn ->
            if (cycleIds.isEmpty()) return@runDb emptyMap()
            val placeholders = cycleIds.joinToString(",") { "?" }
            val result = linkedMapOf<String, MutableList<FarmRecord>>()
            conn.prepare(
                """
                SELECT id, establishment_id, cycle_id, plot_id, record_type, title, notes, occurred_at_epoch_ms,
                       amount, quantity, unit, harvest_kg, unit_price, labour_count, wage_amount,
                       worker_ref_id, product_ref_id, equipment_ref_id, payment_ref_id, photo_uri,
                       created_at_epoch_ms, updated_at_epoch_ms
                FROM farm_records
                WHERE cycle_id IN ($placeholders)
                ORDER BY occurred_at_epoch_ms DESC
                """.trimIndent()
            ).use { stmt ->
                cycleIds.forEachIndexed { idx, id -> stmt.bindText(idx + 1, id) }
                while (stmt.step()) {
                    val rec = readRecord(stmt)
                    result.getOrPut(rec.cycleId) { mutableListOf() }.add(rec)
                }
            }
            result
        }

    override suspend fun insertRecord(record: FarmRecord): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO farm_records(
                id, establishment_id, cycle_id, plot_id, record_type, title, notes, occurred_at_epoch_ms,
                amount, quantity, unit, harvest_kg, unit_price, labour_count, wage_amount,
                worker_ref_id, product_ref_id, equipment_ref_id, payment_ref_id, photo_uri,
                created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, record.id)
            stmt.bindText(2, record.establishmentId)
            stmt.bindText(3, record.cycleId)
            stmt.bindText(4, record.plotId)
            stmt.bindText(5, record.recordType.name)
            stmt.bindText(6, record.title)
            stmt.bindText(7, record.notes)
            stmt.bindLong(8, record.occurredAtEpochMs)
            stmt.bindNullableDouble(9, record.amount)
            stmt.bindNullableDouble(10, record.quantity)
            stmt.bindNullableText(11, record.unit)
            stmt.bindNullableDouble(12, record.harvestKg)
            stmt.bindNullableDouble(13, record.unitPrice)
            stmt.bindNullableInt(14, record.labourCount)
            stmt.bindNullableDouble(15, record.wageAmount)
            stmt.bindNullableText(16, record.workerRefId)
            stmt.bindNullableText(17, record.productRefId)
            stmt.bindNullableText(18, record.equipmentRefId)
            stmt.bindNullableText(19, record.paymentRefId)
            stmt.bindNullableText(20, record.photoUri)
            stmt.bindLong(21, record.createdAtEpochMs)
            stmt.bindLong(22, record.updatedAtEpochMs)
            stmt.step()
        }
        recordsTick.value++
    }

    private fun queryFarms(conn: SQLiteConnection, includeArchived: Boolean): List<Farm> {
        val list = mutableListOf<Farm>()
        val where = if (includeArchived) "" else "WHERE is_archived = 0"
        conn.prepare(
            "SELECT id, owner_uid, name, location, latitude, longitude, total_area, area_unit, notes, is_archived, created_at_epoch_ms, updated_at_epoch_ms FROM farms $where ORDER BY updated_at_epoch_ms DESC"
        ).use { stmt ->
            while (stmt.step()) {
                list += Farm(
                    id = stmt.getText(0),
                    ownerUid = if (stmt.isNull(1)) null else stmt.getText(1),
                    name = stmt.getText(2),
                    location = stmt.getText(3),
                    latitude = if (stmt.isNull(4)) null else stmt.getDouble(4),
                    longitude = if (stmt.isNull(5)) null else stmt.getDouble(5),
                    totalArea = stmt.getDouble(6),
                    areaUnit = AreaUnit.valueOf(stmt.getText(7)),
                    notes = stmt.getText(8),
                    isArchived = stmt.getInt(9) == 1,
                    createdAtEpochMs = stmt.getLong(10),
                    updatedAtEpochMs = stmt.getLong(11),
                )
            }
        }
        return list
    }

    private fun queryPlots(conn: SQLiteConnection, farmId: String): List<LandPlot> {
        val list = mutableListOf<LandPlot>()
        conn.prepare(
            "SELECT id, farm_id, name, area, area_unit, soil_type, notes, is_archived, created_at_epoch_ms, updated_at_epoch_ms FROM land_plots WHERE farm_id = ? AND is_archived = 0 ORDER BY created_at_epoch_ms ASC"
        ).use { stmt ->
            stmt.bindText(1, farmId)
            while (stmt.step()) {
                list += LandPlot(
                    id = stmt.getText(0),
                    farmId = stmt.getText(1),
                    name = stmt.getText(2),
                    area = stmt.getDouble(3),
                    areaUnit = AreaUnit.valueOf(stmt.getText(4)),
                    soilType = stmt.getText(5),
                    notes = stmt.getText(6),
                    isArchived = stmt.getInt(7) == 1,
                    createdAtEpochMs = stmt.getLong(8),
                    updatedAtEpochMs = stmt.getLong(9),
                )
            }
        }
        return list
    }

    private fun queryEstablishments(conn: SQLiteConnection, farmId: String): List<CropEstablishment> {
        val list = mutableListOf<CropEstablishment>()
        conn.prepare(
            "SELECT id, farm_id, plot_id, crop_type, crop_catalog_id, crop_name, variety, cultivation_area, area_unit, planted_at_epoch_ms, lifecycle_strategy, status, notes, created_at_epoch_ms, updated_at_epoch_ms FROM crop_establishments WHERE farm_id = ? ORDER BY planted_at_epoch_ms DESC"
        ).use { stmt ->
            stmt.bindText(1, farmId)
            while (stmt.step()) {
                list += CropEstablishment(
                    id = stmt.getText(0),
                    farmId = stmt.getText(1),
                    plotId = stmt.getText(2),
                    cropType = CropType.valueOf(stmt.getText(3)),
                    cropCatalogId = stmt.getText(4),
                    cropName = stmt.getText(5),
                    variety = stmt.getText(6),
                    cultivationArea = stmt.getDouble(7),
                    areaUnit = AreaUnit.valueOf(stmt.getText(8)),
                    plantedAtEpochMs = stmt.getLong(9),
                    lifecycleStrategy = LifecycleStrategy.valueOf(stmt.getText(10)),
                    status = EstablishmentStatus.valueOf(stmt.getText(11)),
                    notes = stmt.getText(12),
                    createdAtEpochMs = stmt.getLong(13),
                    updatedAtEpochMs = stmt.getLong(14),
                )
            }
        }
        return list
    }

    private fun queryCycles(conn: SQLiteConnection, establishmentId: String): List<ProductionCycle> {
        val list = mutableListOf<ProductionCycle>()
        conn.prepare(
            "SELECT id, establishment_id, parent_cycle_id, cycle_kind, cycle_number, title, started_at_epoch_ms, ended_at_epoch_ms, status, notes, created_at_epoch_ms, updated_at_epoch_ms FROM production_cycles WHERE establishment_id = ? ORDER BY cycle_number DESC"
        ).use { stmt ->
            stmt.bindText(1, establishmentId)
            while (stmt.step()) {
                list += ProductionCycle(
                    id = stmt.getText(0),
                    establishmentId = stmt.getText(1),
                    parentCycleId = if (stmt.isNull(2)) null else stmt.getText(2),
                    cycleKind = CycleKind.valueOf(stmt.getText(3)),
                    cycleNumber = stmt.getInt(4),
                    title = stmt.getText(5),
                    startedAtEpochMs = stmt.getLong(6),
                    endedAtEpochMs = if (stmt.isNull(7)) null else stmt.getLong(7),
                    status = CycleStatus.valueOf(stmt.getText(8)),
                    notes = stmt.getText(9),
                    createdAtEpochMs = stmt.getLong(10),
                    updatedAtEpochMs = stmt.getLong(11),
                )
            }
        }
        return list
    }

    private fun queryRecords(conn: SQLiteConnection, cycleId: String): List<FarmRecord> {
        val list = mutableListOf<FarmRecord>()
        conn.prepare(
            """
            SELECT id, establishment_id, cycle_id, plot_id, record_type, title, notes, occurred_at_epoch_ms,
                   amount, quantity, unit, harvest_kg, unit_price, labour_count, wage_amount,
                   worker_ref_id, product_ref_id, equipment_ref_id, payment_ref_id, photo_uri,
                   created_at_epoch_ms, updated_at_epoch_ms
            FROM farm_records
            WHERE cycle_id = ?
            ORDER BY occurred_at_epoch_ms DESC
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, cycleId)
            while (stmt.step()) {
                list += readRecord(stmt)
            }
        }
        return list
    }

    private fun readRecord(stmt: SQLiteStatement): FarmRecord = FarmRecord(
        id = stmt.getText(0),
        establishmentId = stmt.getText(1),
        cycleId = stmt.getText(2),
        plotId = stmt.getText(3),
        recordType = FarmRecordType.valueOf(stmt.getText(4)),
        title = stmt.getText(5),
        notes = stmt.getText(6),
        occurredAtEpochMs = stmt.getLong(7),
        amount = if (stmt.isNull(8)) null else stmt.getDouble(8),
        quantity = if (stmt.isNull(9)) null else stmt.getDouble(9),
        unit = if (stmt.isNull(10)) null else stmt.getText(10),
        harvestKg = if (stmt.isNull(11)) null else stmt.getDouble(11),
        unitPrice = if (stmt.isNull(12)) null else stmt.getDouble(12),
        labourCount = if (stmt.isNull(13)) null else stmt.getInt(13),
        wageAmount = if (stmt.isNull(14)) null else stmt.getDouble(14),
        workerRefId = if (stmt.isNull(15)) null else stmt.getText(15),
        productRefId = if (stmt.isNull(16)) null else stmt.getText(16),
        equipmentRefId = if (stmt.isNull(17)) null else stmt.getText(17),
        paymentRefId = if (stmt.isNull(18)) null else stmt.getText(18),
        photoUri = if (stmt.isNull(19)) null else stmt.getText(19),
        createdAtEpochMs = stmt.getLong(20),
        updatedAtEpochMs = stmt.getLong(21),
    )

    private fun SQLiteStatement.bindNullableText(index: Int, value: String?) {
        if (value == null) bindNull(index) else bindText(index, value)
    }

    private fun SQLiteStatement.bindNullableDouble(index: Int, value: Double?) {
        if (value == null) bindNull(index) else bindDouble(index, value)
    }

    private fun SQLiteStatement.bindNullableLong(index: Int, value: Long?) {
        if (value == null) bindNull(index) else bindLong(index, value)
    }

    private fun SQLiteStatement.bindNullableInt(index: Int, value: Int?) {
        if (value == null) bindNull(index) else bindInt(index, value)
    }
}
