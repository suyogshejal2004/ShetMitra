package com.suyogshejal.shetmitra.core.database

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.features.farm.domain.ApplicationMethod
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.CropEstablishment
import com.suyogshejal.shetmitra.features.farm.domain.CropObservation
import com.suyogshejal.shetmitra.features.farm.domain.CropProgressPhoto
import com.suyogshejal.shetmitra.features.farm.domain.CropStage
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.CycleKind
import com.suyogshejal.shetmitra.features.farm.domain.CycleStatus
import com.suyogshejal.shetmitra.features.farm.domain.EstablishmentStatus
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseCategory
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseSession
import com.suyogshejal.shetmitra.features.farm.domain.Farm
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecord
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecordType
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityUnit
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerSession
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerType
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationDurationUnit
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationMethod
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationSession
import com.suyogshejal.shetmitra.features.farm.domain.LandPlot
import com.suyogshejal.shetmitra.features.farm.domain.LifecycleStrategy
import com.suyogshejal.shetmitra.features.farm.domain.ObservationCategory
import com.suyogshejal.shetmitra.features.farm.domain.ObservationSeverity
import com.suyogshejal.shetmitra.features.farm.domain.ObservationStatus
import com.suyogshejal.shetmitra.features.farm.domain.PhotoCategory
import com.suyogshejal.shetmitra.features.farm.domain.ProductionCycle
import com.suyogshejal.shetmitra.features.farm.domain.SprayCategory
import com.suyogshejal.shetmitra.features.farm.domain.SprayProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.SprayProductUnit
import com.suyogshejal.shetmitra.features.farm.domain.SprayPurpose
import com.suyogshejal.shetmitra.features.farm.domain.SpraySession
import com.suyogshejal.shetmitra.features.farm.domain.WaterSource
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
    private val photosTick = MutableStateFlow(0L)
    private val fertTick = MutableStateFlow(0L)
    private val sprayTick = MutableStateFlow(0L)
    private val obsTick = MutableStateFlow(0L)
    private val irrigationTick = MutableStateFlow(0L)
    private val expenseTick = MutableStateFlow(0L)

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
                       worker_ref_id, product_ref_id, equipment_ref_id, payment_ref_id, source_session_id, photo_uri,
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
        insertOrReplaceRecord(conn, record)
        recordsTick.value++
    }

    override suspend fun upsertRecordBySourceSession(record: FarmRecord): AppResult<Unit> = engine.runDb { conn ->
        val sid = record.sourceSessionId
        if (sid != null) {
            conn.prepare("DELETE FROM farm_records WHERE source_session_id = ?").use { stmt ->
                stmt.bindText(1, sid)
                stmt.step()
            }
        }
        insertOrReplaceRecord(conn, record)
        recordsTick.value++
    }

    override suspend fun deleteRecordsBySourceSession(sourceSessionId: String): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare("DELETE FROM farm_records WHERE source_session_id = ?").use { stmt ->
            stmt.bindText(1, sourceSessionId)
            stmt.step()
        }
        recordsTick.value++
    }

    private fun insertOrReplaceRecord(conn: SQLiteConnection, record: FarmRecord) {
        conn.prepare(
            """
            INSERT OR REPLACE INTO farm_records(
                id, establishment_id, cycle_id, plot_id, record_type, title, notes, occurred_at_epoch_ms,
                amount, quantity, unit, harvest_kg, unit_price, labour_count, wage_amount,
                worker_ref_id, product_ref_id, equipment_ref_id, payment_ref_id, source_session_id, photo_uri,
                created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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
            stmt.bindNullableText(20, record.sourceSessionId)
            stmt.bindNullableText(21, record.photoUri)
            stmt.bindLong(22, record.createdAtEpochMs)
            stmt.bindLong(23, record.updatedAtEpochMs)
            stmt.step()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeProgressPhotos(cycleId: String): Flow<List<CropProgressPhoto>> =
        photosTick.mapLatest {
            engine.withConnection { conn -> queryProgressPhotos(conn, cycleId) }
        }

    override suspend fun upsertProgressPhoto(photo: CropProgressPhoto): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO crop_progress_photos(
                id, establishment_id, cycle_id, plot_id, local_file_path, photo_date_epoch_ms,
                crop_stage, category, notes, latitude, longitude, observation_id,
                created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                photo_date_epoch_ms = excluded.photo_date_epoch_ms,
                crop_stage = excluded.crop_stage,
                category = excluded.category,
                notes = excluded.notes,
                updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                version = version + 1,
                sync_state = 'PENDING_UPDATE'
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, photo.id)
            stmt.bindText(2, photo.establishmentId)
            stmt.bindText(3, photo.cycleId)
            stmt.bindText(4, photo.plotId)
            stmt.bindText(5, photo.localFilePath)
            stmt.bindLong(6, photo.photoDateEpochMs)
            stmt.bindText(7, photo.cropStage.name)
            stmt.bindText(8, photo.category.name)
            stmt.bindText(9, photo.notes)
            stmt.bindNullableDouble(10, photo.latitude)
            stmt.bindNullableDouble(11, photo.longitude)
            stmt.bindNullableText(12, photo.observationId)
            stmt.bindLong(13, photo.createdAtEpochMs)
            stmt.bindLong(14, photo.updatedAtEpochMs)
            stmt.step()
        }
        photosTick.value++
    }

    override suspend fun deleteProgressPhoto(photoId: String): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare("DELETE FROM crop_progress_photos WHERE id = ?").use { stmt ->
            stmt.bindText(1, photoId)
            stmt.step()
        }
        photosTick.value++
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeFertilizerSessions(cycleId: String): Flow<List<FertilizerSession>> =
        fertTick.mapLatest {
            engine.withConnection { conn -> queryFertilizerSessions(conn, cycleId) }
        }

    override suspend fun upsertFertilizerSession(session: FertilizerSession): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO fertilizer_sessions(
                id, establishment_id, cycle_id, plot_id, applied_at_epoch_ms, applied_area, area_unit,
                application_method, notes, product_cost_total, labour_cost, other_cost, total_expense,
                photo_uri, created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                applied_at_epoch_ms = excluded.applied_at_epoch_ms,
                applied_area = excluded.applied_area,
                area_unit = excluded.area_unit,
                application_method = excluded.application_method,
                notes = excluded.notes,
                product_cost_total = excluded.product_cost_total,
                labour_cost = excluded.labour_cost,
                other_cost = excluded.other_cost,
                total_expense = excluded.total_expense,
                photo_uri = excluded.photo_uri,
                updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                version = version + 1,
                sync_state = 'PENDING_UPDATE'
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, session.id)
            stmt.bindText(2, session.establishmentId)
            stmt.bindText(3, session.cycleId)
            stmt.bindText(4, session.plotId)
            stmt.bindLong(5, session.appliedAtEpochMs)
            stmt.bindDouble(6, session.appliedArea)
            stmt.bindText(7, session.areaUnit.name)
            stmt.bindText(8, session.applicationMethod.name)
            stmt.bindText(9, session.notes)
            stmt.bindNullableDouble(10, session.productCostTotal)
            stmt.bindNullableDouble(11, session.labourCost)
            stmt.bindNullableDouble(12, session.otherCost)
            stmt.bindNullableDouble(13, session.totalExpense)
            stmt.bindNullableText(14, session.photoUri)
            stmt.bindLong(15, session.createdAtEpochMs)
            stmt.bindLong(16, session.updatedAtEpochMs)
            stmt.step()
        }
        conn.prepare("DELETE FROM fertilizer_products WHERE session_id = ?").use { stmt ->
            stmt.bindText(1, session.id)
            stmt.step()
        }
        session.products.forEach { prod ->
            conn.prepare(
                """
                INSERT INTO fertilizer_products(
                    id, session_id, product_name, fertilizer_type, brand, quantity, quantity_unit,
                    bag_weight_kg, custom_unit_label, product_cost, photo_uri
                ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent()
            ).use { stmt ->
                stmt.bindText(1, prod.id)
                stmt.bindText(2, session.id)
                stmt.bindText(3, prod.productName)
                stmt.bindText(4, prod.fertilizerType.name)
                stmt.bindText(5, prod.brand)
                stmt.bindDouble(6, prod.quantity)
                stmt.bindText(7, prod.quantityUnit.name)
                stmt.bindNullableDouble(8, prod.bagWeightKg)
                stmt.bindText(9, prod.customUnitLabel)
                stmt.bindNullableDouble(10, prod.productCost)
                stmt.bindNullableText(11, prod.photoUri)
                stmt.step()
            }
        }
        fertTick.value++
    }

    override suspend fun deleteFertilizerSession(sessionId: String): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare("DELETE FROM fertilizer_products WHERE session_id = ?").use { stmt ->
            stmt.bindText(1, sessionId)
            stmt.step()
        }
        conn.prepare("DELETE FROM fertilizer_sessions WHERE id = ?").use { stmt ->
            stmt.bindText(1, sessionId)
            stmt.step()
        }
        fertTick.value++
    }

    override suspend fun getRecentFertilizerProductNames(limit: Int): List<String> =
        engine.withConnection { conn ->
            val list = mutableListOf<String>()
            conn.prepare(
                """
                SELECT DISTINCT fp.product_name
                FROM fertilizer_products fp
                JOIN fertilizer_sessions fs ON fs.id = fp.session_id
                ORDER BY fs.applied_at_epoch_ms DESC
                LIMIT ?
                """.trimIndent()
            ).use { stmt ->
                stmt.bindInt(1, limit)
                while (stmt.step()) {
                    list += stmt.getText(0)
                }
            }
            list
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeSpraySessions(cycleId: String): Flow<List<SpraySession>> =
        sprayTick.mapLatest {
            engine.withConnection { conn -> querySpraySessions(conn, cycleId) }
        }

    override suspend fun upsertSpraySession(session: SpraySession): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO spray_sessions(
                id, establishment_id, cycle_id, plot_id, applied_at_epoch_ms, purpose, target_name,
                linked_observation_id, water_volume_liters, applied_area, area_unit, application_method,
                pre_harvest_interval_days, re_entry_interval_hours, label_reference, safety_notes,
                product_cost_total, labour_cost, other_cost, total_expense, photo_uri,
                created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                applied_at_epoch_ms = excluded.applied_at_epoch_ms,
                purpose = excluded.purpose,
                target_name = excluded.target_name,
                linked_observation_id = excluded.linked_observation_id,
                water_volume_liters = excluded.water_volume_liters,
                applied_area = excluded.applied_area,
                area_unit = excluded.area_unit,
                application_method = excluded.application_method,
                pre_harvest_interval_days = excluded.pre_harvest_interval_days,
                re_entry_interval_hours = excluded.re_entry_interval_hours,
                label_reference = excluded.label_reference,
                safety_notes = excluded.safety_notes,
                product_cost_total = excluded.product_cost_total,
                labour_cost = excluded.labour_cost,
                other_cost = excluded.other_cost,
                total_expense = excluded.total_expense,
                photo_uri = excluded.photo_uri,
                updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                version = version + 1,
                sync_state = 'PENDING_UPDATE'
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, session.id)
            stmt.bindText(2, session.establishmentId)
            stmt.bindText(3, session.cycleId)
            stmt.bindText(4, session.plotId)
            stmt.bindLong(5, session.appliedAtEpochMs)
            stmt.bindText(6, session.purpose.name)
            stmt.bindText(7, session.targetName)
            stmt.bindNullableText(8, session.linkedObservationId)
            stmt.bindNullableDouble(9, session.waterVolumeLiters)
            stmt.bindDouble(10, session.appliedArea)
            stmt.bindText(11, session.areaUnit.name)
            stmt.bindText(12, session.applicationMethod.name)
            stmt.bindNullableInt(13, session.preHarvestIntervalDays)
            stmt.bindNullableInt(14, session.reEntryIntervalHours)
            stmt.bindText(15, session.labelReference)
            stmt.bindText(16, session.safetyNotes)
            stmt.bindNullableDouble(17, session.productCostTotal)
            stmt.bindNullableDouble(18, session.labourCost)
            stmt.bindNullableDouble(19, session.otherCost)
            stmt.bindNullableDouble(20, session.totalExpense)
            stmt.bindNullableText(21, session.photoUri)
            stmt.bindLong(22, session.createdAtEpochMs)
            stmt.bindLong(23, session.updatedAtEpochMs)
            stmt.step()
        }
        conn.prepare("DELETE FROM spray_products WHERE session_id = ?").use { stmt ->
            stmt.bindText(1, session.id)
            stmt.step()
        }
        session.products.forEach { prod ->
            conn.prepare(
                """
                INSERT INTO spray_products(
                    id, session_id, product_name, brand, category, active_ingredient, quantity, quantity_unit, product_cost
                ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent()
            ).use { stmt ->
                stmt.bindText(1, prod.id)
                stmt.bindText(2, session.id)
                stmt.bindText(3, prod.productName)
                stmt.bindText(4, prod.brand)
                stmt.bindText(5, prod.category.name)
                stmt.bindText(6, prod.activeIngredient)
                stmt.bindDouble(7, prod.quantity)
                stmt.bindText(8, prod.quantityUnit.name)
                stmt.bindNullableDouble(9, prod.productCost)
                stmt.step()
            }
        }
        sprayTick.value++
    }

    override suspend fun deleteSpraySession(sessionId: String): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare("DELETE FROM spray_products WHERE session_id = ?").use { stmt ->
            stmt.bindText(1, sessionId)
            stmt.step()
        }
        conn.prepare("DELETE FROM spray_sessions WHERE id = ?").use { stmt ->
            stmt.bindText(1, sessionId)
            stmt.step()
        }
        sprayTick.value++
    }

    override suspend fun getRecentSprayProductNames(limit: Int): List<String> =
        engine.withConnection { conn ->
            val list = mutableListOf<String>()
            conn.prepare(
                """
                SELECT DISTINCT sp.product_name
                FROM spray_products sp
                JOIN spray_sessions ss ON ss.id = sp.session_id
                ORDER BY ss.applied_at_epoch_ms DESC
                LIMIT ?
                """.trimIndent()
            ).use { stmt ->
                stmt.bindInt(1, limit)
                while (stmt.step()) {
                    list += stmt.getText(0)
                }
            }
            list
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeObservations(cycleId: String): Flow<List<CropObservation>> =
        obsTick.mapLatest {
            engine.withConnection { conn -> queryObservations(conn, cycleId) }
        }

    override suspend fun upsertObservation(observation: CropObservation): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO crop_observations(
                id, establishment_id, cycle_id, plot_id, observed_at_epoch_ms, category, title,
                description, severity, status, photo_uri, created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                observed_at_epoch_ms = excluded.observed_at_epoch_ms,
                category = excluded.category,
                title = excluded.title,
                description = excluded.description,
                severity = excluded.severity,
                status = excluded.status,
                photo_uri = excluded.photo_uri,
                updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                version = version + 1,
                sync_state = 'PENDING_UPDATE'
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, observation.id)
            stmt.bindText(2, observation.establishmentId)
            stmt.bindText(3, observation.cycleId)
            stmt.bindText(4, observation.plotId)
            stmt.bindLong(5, observation.observedAtEpochMs)
            stmt.bindText(6, observation.category.name)
            stmt.bindText(7, observation.title)
            stmt.bindText(8, observation.description)
            stmt.bindNullableText(9, observation.severity?.name)
            stmt.bindText(10, observation.status.name)
            stmt.bindNullableText(11, observation.photoUri)
            stmt.bindLong(12, observation.createdAtEpochMs)
            stmt.bindLong(13, observation.updatedAtEpochMs)
            stmt.step()
        }
        obsTick.value++
    }

    override suspend fun deleteObservation(observationId: String): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare("DELETE FROM crop_observations WHERE id = ?").use { stmt ->
            stmt.bindText(1, observationId)
            stmt.step()
        }
        obsTick.value++
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeIrrigationSessions(cycleId: String): Flow<List<IrrigationSession>> =
        irrigationTick.mapLatest {
            engine.withConnection { conn -> queryIrrigationSessions(conn, cycleId) }
        }

    override suspend fun upsertIrrigationSession(session: IrrigationSession): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO irrigation_sessions(
                id, establishment_id, cycle_id, plot_id, irrigated_at_epoch_ms,
                method, custom_method, water_source, custom_water_source,
                duration_value, duration_unit, irrigated_area, area_unit,
                expense, notes, photo_uri, created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                irrigated_at_epoch_ms = excluded.irrigated_at_epoch_ms,
                method = excluded.method,
                custom_method = excluded.custom_method,
                water_source = excluded.water_source,
                custom_water_source = excluded.custom_water_source,
                duration_value = excluded.duration_value,
                duration_unit = excluded.duration_unit,
                irrigated_area = excluded.irrigated_area,
                area_unit = excluded.area_unit,
                expense = excluded.expense,
                notes = excluded.notes,
                photo_uri = excluded.photo_uri,
                updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                version = version + 1,
                sync_state = 'PENDING_UPDATE'
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, session.id)
            stmt.bindText(2, session.establishmentId)
            stmt.bindText(3, session.cycleId)
            stmt.bindText(4, session.plotId)
            stmt.bindLong(5, session.irrigatedAtEpochMs)
            stmt.bindText(6, session.method.name)
            stmt.bindText(7, session.customMethod)
            stmt.bindText(8, session.waterSource.name)
            stmt.bindText(9, session.customWaterSource)
            stmt.bindDouble(10, session.durationValue)
            stmt.bindText(11, session.durationUnit.name)
            stmt.bindDouble(12, session.irrigatedArea)
            stmt.bindText(13, session.areaUnit.name)
            stmt.bindNullableDouble(14, session.expense)
            stmt.bindText(15, session.notes)
            stmt.bindNullableText(16, session.photoUri)
            stmt.bindLong(17, session.createdAtEpochMs)
            stmt.bindLong(18, session.updatedAtEpochMs)
            stmt.step()
        }
        irrigationTick.value++
    }

    override suspend fun deleteIrrigationSession(sessionId: String): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare("DELETE FROM irrigation_sessions WHERE id = ?").use { stmt ->
            stmt.bindText(1, sessionId)
            stmt.step()
        }
        irrigationTick.value++
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeExpenseSessionsByFarm(farmId: String): Flow<List<ExpenseSession>> =
        expenseTick.mapLatest {
            engine.withConnection { conn ->
                queryExpenseSessions(
                    conn = conn,
                    whereClause = "WHERE farm_id = ?",
                    arg = farmId,
                )
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeExpenseSessionsByCycle(cycleId: String): Flow<List<ExpenseSession>> =
        expenseTick.mapLatest {
            engine.withConnection { conn ->
                queryExpenseSessions(
                    conn = conn,
                    whereClause = "WHERE cycle_id = ?",
                    arg = cycleId,
                )
            }
        }

    override suspend fun upsertExpenseSession(session: ExpenseSession): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare(
            """
            INSERT INTO expense_sessions(
                id, farm_id, establishment_id, cycle_id, plot_id, occurred_at_epoch_ms,
                category, custom_category, amount, notes, photo_uri,
                created_at_epoch_ms, updated_at_epoch_ms
            ) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                farm_id = excluded.farm_id,
                establishment_id = excluded.establishment_id,
                cycle_id = excluded.cycle_id,
                plot_id = excluded.plot_id,
                occurred_at_epoch_ms = excluded.occurred_at_epoch_ms,
                category = excluded.category,
                custom_category = excluded.custom_category,
                amount = excluded.amount,
                notes = excluded.notes,
                photo_uri = excluded.photo_uri,
                updated_at_epoch_ms = excluded.updated_at_epoch_ms,
                version = version + 1,
                sync_state = 'PENDING_UPDATE'
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, session.id)
            stmt.bindText(2, session.farmId)
            stmt.bindNullableText(3, session.establishmentId)
            stmt.bindNullableText(4, session.cycleId)
            stmt.bindNullableText(5, session.plotId)
            stmt.bindLong(6, session.occurredAtEpochMs)
            stmt.bindText(7, session.category.name)
            stmt.bindText(8, session.customCategory)
            stmt.bindDouble(9, session.amount)
            stmt.bindText(10, session.notes)
            stmt.bindNullableText(11, session.photoUri)
            stmt.bindLong(12, session.createdAtEpochMs)
            stmt.bindLong(13, session.updatedAtEpochMs)
            stmt.step()
        }
        expenseTick.value++
    }

    override suspend fun deleteExpenseSession(sessionId: String): AppResult<Unit> = engine.runDb { conn ->
        conn.prepare("DELETE FROM expense_sessions WHERE id = ?").use { stmt ->
            stmt.bindText(1, sessionId)
            stmt.step()
        }
        expenseTick.value++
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
                   worker_ref_id, product_ref_id, equipment_ref_id, payment_ref_id, source_session_id, photo_uri,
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
        sourceSessionId = if (stmt.isNull(19)) null else stmt.getText(19),
        photoUri = if (stmt.isNull(20)) null else stmt.getText(20),
        createdAtEpochMs = stmt.getLong(21),
        updatedAtEpochMs = stmt.getLong(22),
    )

    private fun queryProgressPhotos(conn: SQLiteConnection, cycleId: String): List<CropProgressPhoto> {
        val list = mutableListOf<CropProgressPhoto>()
        conn.prepare(
            """
            SELECT id, establishment_id, cycle_id, plot_id, local_file_path, photo_date_epoch_ms,
                   crop_stage, category, notes, latitude, longitude, observation_id,
                   created_at_epoch_ms, updated_at_epoch_ms
            FROM crop_progress_photos WHERE cycle_id = ? ORDER BY photo_date_epoch_ms DESC
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, cycleId)
            while (stmt.step()) {
                list += CropProgressPhoto(
                    id = stmt.getText(0),
                    establishmentId = stmt.getText(1),
                    cycleId = stmt.getText(2),
                    plotId = stmt.getText(3),
                    localFilePath = stmt.getText(4),
                    photoDateEpochMs = stmt.getLong(5),
                    cropStage = CropStage.valueOf(stmt.getText(6)),
                    category = PhotoCategory.valueOf(stmt.getText(7)),
                    notes = stmt.getText(8),
                    latitude = if (stmt.isNull(9)) null else stmt.getDouble(9),
                    longitude = if (stmt.isNull(10)) null else stmt.getDouble(10),
                    observationId = if (stmt.isNull(11)) null else stmt.getText(11),
                    createdAtEpochMs = stmt.getLong(12),
                    updatedAtEpochMs = stmt.getLong(13),
                )
            }
        }
        return list
    }

    private fun queryFertilizerSessions(conn: SQLiteConnection, cycleId: String): List<FertilizerSession> {
        val sessions = mutableListOf<FertilizerSession>()
        conn.prepare(
            """
            SELECT id, establishment_id, cycle_id, plot_id, applied_at_epoch_ms, applied_area, area_unit,
                   application_method, notes, product_cost_total, labour_cost, other_cost, total_expense,
                   photo_uri, created_at_epoch_ms, updated_at_epoch_ms
            FROM fertilizer_sessions WHERE cycle_id = ? ORDER BY applied_at_epoch_ms DESC
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, cycleId)
            while (stmt.step()) {
                val sid = stmt.getText(0)
                sessions += FertilizerSession(
                    id = sid,
                    establishmentId = stmt.getText(1),
                    cycleId = stmt.getText(2),
                    plotId = stmt.getText(3),
                    appliedAtEpochMs = stmt.getLong(4),
                    appliedArea = stmt.getDouble(5),
                    areaUnit = AreaUnit.valueOf(stmt.getText(6)),
                    applicationMethod = ApplicationMethod.valueOf(stmt.getText(7)),
                    notes = stmt.getText(8),
                    productCostTotal = if (stmt.isNull(9)) null else stmt.getDouble(9),
                    labourCost = if (stmt.isNull(10)) null else stmt.getDouble(10),
                    otherCost = if (stmt.isNull(11)) null else stmt.getDouble(11),
                    totalExpense = if (stmt.isNull(12)) null else stmt.getDouble(12),
                    photoUri = if (stmt.isNull(13)) null else stmt.getText(13),
                    products = queryFertilizerProducts(conn, sid),
                    createdAtEpochMs = stmt.getLong(14),
                    updatedAtEpochMs = stmt.getLong(15),
                )
            }
        }
        return sessions
    }

    private fun queryFertilizerProducts(conn: SQLiteConnection, sessionId: String): List<FertilizerProductEntry> {
        val list = mutableListOf<FertilizerProductEntry>()
        conn.prepare(
            "SELECT id, session_id, product_name, fertilizer_type, brand, quantity, quantity_unit, bag_weight_kg, custom_unit_label, product_cost, photo_uri FROM fertilizer_products WHERE session_id = ?"
        ).use { stmt ->
            stmt.bindText(1, sessionId)
            while (stmt.step()) {
                list += FertilizerProductEntry(
                    id = stmt.getText(0),
                    sessionId = stmt.getText(1),
                    productName = stmt.getText(2),
                    fertilizerType = FertilizerType.valueOf(stmt.getText(3)),
                    brand = stmt.getText(4),
                    quantity = stmt.getDouble(5),
                    quantityUnit = FertilizerQuantityUnit.valueOf(stmt.getText(6)),
                    bagWeightKg = if (stmt.isNull(7)) null else stmt.getDouble(7),
                    customUnitLabel = stmt.getText(8),
                    productCost = if (stmt.isNull(9)) null else stmt.getDouble(9),
                    photoUri = if (stmt.isNull(10)) null else stmt.getText(10),
                )
            }
        }
        return list
    }

    private fun querySpraySessions(conn: SQLiteConnection, cycleId: String): List<SpraySession> {
        val sessions = mutableListOf<SpraySession>()
        conn.prepare(
            """
            SELECT id, establishment_id, cycle_id, plot_id, applied_at_epoch_ms, purpose, target_name,
                   linked_observation_id, water_volume_liters, applied_area, area_unit, application_method,
                   pre_harvest_interval_days, re_entry_interval_hours, label_reference, safety_notes,
                   product_cost_total, labour_cost, other_cost, total_expense, photo_uri,
                   created_at_epoch_ms, updated_at_epoch_ms
            FROM spray_sessions WHERE cycle_id = ? ORDER BY applied_at_epoch_ms DESC
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, cycleId)
            while (stmt.step()) {
                val sid = stmt.getText(0)
                sessions += SpraySession(
                    id = sid,
                    establishmentId = stmt.getText(1),
                    cycleId = stmt.getText(2),
                    plotId = stmt.getText(3),
                    appliedAtEpochMs = stmt.getLong(4),
                    purpose = SprayPurpose.valueOf(stmt.getText(5)),
                    targetName = stmt.getText(6),
                    linkedObservationId = if (stmt.isNull(7)) null else stmt.getText(7),
                    waterVolumeLiters = if (stmt.isNull(8)) null else stmt.getDouble(8),
                    appliedArea = stmt.getDouble(9),
                    areaUnit = AreaUnit.valueOf(stmt.getText(10)),
                    applicationMethod = ApplicationMethod.valueOf(stmt.getText(11)),
                    preHarvestIntervalDays = if (stmt.isNull(12)) null else stmt.getInt(12),
                    reEntryIntervalHours = if (stmt.isNull(13)) null else stmt.getInt(13),
                    labelReference = stmt.getText(14),
                    safetyNotes = stmt.getText(15),
                    productCostTotal = if (stmt.isNull(16)) null else stmt.getDouble(16),
                    labourCost = if (stmt.isNull(17)) null else stmt.getDouble(17),
                    otherCost = if (stmt.isNull(18)) null else stmt.getDouble(18),
                    totalExpense = if (stmt.isNull(19)) null else stmt.getDouble(19),
                    photoUri = if (stmt.isNull(20)) null else stmt.getText(20),
                    products = querySprayProducts(conn, sid),
                    createdAtEpochMs = stmt.getLong(21),
                    updatedAtEpochMs = stmt.getLong(22),
                )
            }
        }
        return sessions
    }

    private fun querySprayProducts(conn: SQLiteConnection, sessionId: String): List<SprayProductEntry> {
        val list = mutableListOf<SprayProductEntry>()
        conn.prepare(
            "SELECT id, session_id, product_name, brand, category, active_ingredient, quantity, quantity_unit, product_cost FROM spray_products WHERE session_id = ?"
        ).use { stmt ->
            stmt.bindText(1, sessionId)
            while (stmt.step()) {
                list += SprayProductEntry(
                    id = stmt.getText(0),
                    sessionId = stmt.getText(1),
                    productName = stmt.getText(2),
                    brand = stmt.getText(3),
                    category = SprayCategory.valueOf(stmt.getText(4)),
                    activeIngredient = stmt.getText(5),
                    quantity = stmt.getDouble(6),
                    quantityUnit = SprayProductUnit.valueOf(stmt.getText(7)),
                    productCost = if (stmt.isNull(8)) null else stmt.getDouble(8),
                )
            }
        }
        return list
    }

    private fun queryObservations(conn: SQLiteConnection, cycleId: String): List<CropObservation> {
        val list = mutableListOf<CropObservation>()
        conn.prepare(
            """
            SELECT id, establishment_id, cycle_id, plot_id, observed_at_epoch_ms, category, title,
                   description, severity, status, photo_uri, created_at_epoch_ms, updated_at_epoch_ms
            FROM crop_observations WHERE cycle_id = ? ORDER BY observed_at_epoch_ms DESC
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, cycleId)
            while (stmt.step()) {
                list += CropObservation(
                    id = stmt.getText(0),
                    establishmentId = stmt.getText(1),
                    cycleId = stmt.getText(2),
                    plotId = stmt.getText(3),
                    observedAtEpochMs = stmt.getLong(4),
                    category = ObservationCategory.valueOf(stmt.getText(5)),
                    title = stmt.getText(6),
                    description = stmt.getText(7),
                    severity = if (stmt.isNull(8)) null else ObservationSeverity.valueOf(stmt.getText(8)),
                    status = ObservationStatus.valueOf(stmt.getText(9)),
                    photoUri = if (stmt.isNull(10)) null else stmt.getText(10),
                    createdAtEpochMs = stmt.getLong(11),
                    updatedAtEpochMs = stmt.getLong(12),
                )
            }
        }
        return list
    }

    private fun queryIrrigationSessions(conn: SQLiteConnection, cycleId: String): List<IrrigationSession> {
        val list = mutableListOf<IrrigationSession>()
        conn.prepare(
            """
            SELECT id, establishment_id, cycle_id, plot_id, irrigated_at_epoch_ms,
                   method, custom_method, water_source, custom_water_source,
                   duration_value, duration_unit, irrigated_area, area_unit,
                   expense, notes, photo_uri, created_at_epoch_ms, updated_at_epoch_ms
            FROM irrigation_sessions WHERE cycle_id = ? ORDER BY irrigated_at_epoch_ms DESC
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, cycleId)
            while (stmt.step()) {
                list += IrrigationSession(
                    id = stmt.getText(0),
                    establishmentId = stmt.getText(1),
                    cycleId = stmt.getText(2),
                    plotId = stmt.getText(3),
                    irrigatedAtEpochMs = stmt.getLong(4),
                    method = IrrigationMethod.valueOf(stmt.getText(5)),
                    customMethod = stmt.getText(6),
                    waterSource = WaterSource.valueOf(stmt.getText(7)),
                    customWaterSource = stmt.getText(8),
                    durationValue = stmt.getDouble(9),
                    durationUnit = IrrigationDurationUnit.valueOf(stmt.getText(10)),
                    irrigatedArea = stmt.getDouble(11),
                    areaUnit = AreaUnit.valueOf(stmt.getText(12)),
                    expense = if (stmt.isNull(13)) null else stmt.getDouble(13),
                    notes = stmt.getText(14),
                    photoUri = if (stmt.isNull(15)) null else stmt.getText(15),
                    createdAtEpochMs = stmt.getLong(16),
                    updatedAtEpochMs = stmt.getLong(17),
                )
            }
        }
        return list
    }

    private fun queryExpenseSessions(
        conn: SQLiteConnection,
        whereClause: String,
        arg: String,
    ): List<ExpenseSession> {
        val list = mutableListOf<ExpenseSession>()
        conn.prepare(
            """
            SELECT id, farm_id, establishment_id, cycle_id, plot_id, occurred_at_epoch_ms,
                   category, custom_category, amount, notes, photo_uri,
                   created_at_epoch_ms, updated_at_epoch_ms
            FROM expense_sessions $whereClause ORDER BY occurred_at_epoch_ms DESC
            """.trimIndent()
        ).use { stmt ->
            stmt.bindText(1, arg)
            while (stmt.step()) {
                list += ExpenseSession(
                    id = stmt.getText(0),
                    farmId = stmt.getText(1),
                    establishmentId = if (stmt.isNull(2)) null else stmt.getText(2),
                    cycleId = if (stmt.isNull(3)) null else stmt.getText(3),
                    plotId = if (stmt.isNull(4)) null else stmt.getText(4),
                    occurredAtEpochMs = stmt.getLong(5),
                    category = ExpenseCategory.valueOf(stmt.getText(6)),
                    customCategory = stmt.getText(7),
                    amount = stmt.getDouble(8),
                    notes = stmt.getText(9),
                    photoUri = if (stmt.isNull(10)) null else stmt.getText(10),
                    createdAtEpochMs = stmt.getLong(11),
                    updatedAtEpochMs = stmt.getLong(12),
                )
            }
        }
        return list
    }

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
