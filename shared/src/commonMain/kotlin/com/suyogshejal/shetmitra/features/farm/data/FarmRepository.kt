package com.suyogshejal.shetmitra.features.farm.data

import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.core.database.AppDatabaseFoundation
import com.suyogshejal.shetmitra.core.sync.PendingOperation
import com.suyogshejal.shetmitra.core.sync.SyncOperationType
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.ComparisonResult
import com.suyogshejal.shetmitra.features.farm.domain.CropEstablishment
import com.suyogshejal.shetmitra.features.farm.domain.CropLifecyclePolicy
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.CycleStatus
import com.suyogshejal.shetmitra.features.farm.domain.EstablishmentStatus
import com.suyogshejal.shetmitra.features.farm.domain.Farm
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecord
import com.suyogshejal.shetmitra.features.farm.domain.LandPlot
import com.suyogshejal.shetmitra.features.farm.domain.ProductionCycle
import com.suyogshejal.shetmitra.features.farm.domain.SeasonComparisonEngine
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

/**
 * Offline-first repository for Farms, Land Plots, Crop Establishments,
 * Production Cycles, Farm Records, and Season Comparisons.
 */
class FarmRepository(
    private val database: AppDatabaseFoundation,
) {
    private var idCounter = 0L

    private fun newId(prefix: String, nowMs: Long): String {
        idCounter++
        val rand = Random.nextInt(1000, 9999)
        return "${prefix}_${nowMs}_${idCounter}_$rand"
    }

    fun observeFarms(includeArchived: Boolean = false): Flow<List<Farm>> =
        database.farmStore.observeFarms(includeArchived)

    fun observePlots(farmId: String): Flow<List<LandPlot>> =
        database.farmStore.observePlots(farmId)

    fun observeEstablishments(farmId: String): Flow<List<CropEstablishment>> =
        database.farmStore.observeEstablishments(farmId)

    fun observeCycles(establishmentId: String): Flow<List<ProductionCycle>> =
        database.farmStore.observeCycles(establishmentId)

    fun observeRecords(cycleId: String): Flow<List<FarmRecord>> =
        database.farmStore.observeRecords(cycleId)

    suspend fun saveFarm(
        existingId: String? = null,
        ownerUid: String?,
        name: String,
        location: String,
        totalArea: Double,
        areaUnit: AreaUnit,
        latitude: Double? = null,
        longitude: Double? = null,
        notes: String = "",
        nowMs: Long,
    ): AppResult<Farm> {
        val id = existingId ?: newId("farm", nowMs)
        val farm = Farm(
            id = id,
            ownerUid = ownerUid,
            name = name.trim(),
            location = location.trim(),
            latitude = latitude,
            longitude = longitude,
            totalArea = totalArea,
            areaUnit = areaUnit,
            notes = notes.trim(),
            createdAtEpochMs = nowMs,
            updatedAtEpochMs = nowMs,
        )
        return database.transactionRunner.runInTransaction {
            val res = database.farmStore.upsertFarm(farm)
            if (res.isError) return@runInTransaction AppResult.Error((res as AppResult.Error).error, res.cause)
            enqueueOp("farm", id, if (existingId == null) SyncOperationType.CREATE else SyncOperationType.UPDATE, farm.name, nowMs)
            AppResult.Success(farm)
        }
    }

    suspend fun setFarmArchived(farmId: String, archived: Boolean, nowMs: Long): AppResult<Unit> =
        database.transactionRunner.runInTransaction {
            val res = database.farmStore.setFarmArchived(farmId, archived, nowMs)
            if (res.isSuccess) {
                enqueueOp("farm", farmId, SyncOperationType.UPDATE, """{"archived":$archived}""", nowMs)
            }
            res
        }

    suspend fun savePlot(
        existingId: String? = null,
        farmId: String,
        name: String,
        area: Double,
        areaUnit: AreaUnit,
        soilType: String = "",
        notes: String = "",
        nowMs: Long,
    ): AppResult<LandPlot> {
        val id = existingId ?: newId("plot", nowMs)
        val plot = LandPlot(
            id = id,
            farmId = farmId,
            name = name.trim(),
            area = area,
            areaUnit = areaUnit,
            soilType = soilType.trim(),
            notes = notes.trim(),
            createdAtEpochMs = nowMs,
            updatedAtEpochMs = nowMs,
        )
        return database.transactionRunner.runInTransaction {
            val res = database.farmStore.upsertPlot(plot)
            if (res.isError) return@runInTransaction AppResult.Error((res as AppResult.Error).error, res.cause)
            enqueueOp("land_plot", id, if (existingId == null) SyncOperationType.CREATE else SyncOperationType.UPDATE, plot.name, nowMs)
            AppResult.Success(plot)
        }
    }

    suspend fun createEstablishmentWithInitialCycle(
        farmId: String,
        plotId: String,
        cropType: CropType,
        cropCatalogId: String = "",
        cropName: String = "",
        variety: String,
        cultivationArea: Double,
        areaUnit: AreaUnit,
        initialCycleTitle: String,
        plantedAtEpochMs: Long? = null,
        notes: String = "",
        nowMs: Long,
    ): AppResult<Pair<CropEstablishment, ProductionCycle>> {
        val strategy = CropLifecyclePolicy.defaultStrategyFor(cropType)
        val estId = newId("est", nowMs)
        val cycleId = newId("cyc", nowMs)
        val effectivePlantedAt = plantedAtEpochMs ?: nowMs
        val establishment = CropEstablishment(
            id = estId,
            farmId = farmId,
            plotId = plotId,
            cropType = cropType,
            cropCatalogId = cropCatalogId.trim(),
            cropName = cropName.trim(),
            variety = variety.trim(),
            cultivationArea = cultivationArea,
            areaUnit = areaUnit,
            plantedAtEpochMs = effectivePlantedAt,
            lifecycleStrategy = strategy,
            status = EstablishmentStatus.ACTIVE,
            notes = notes.trim(),
            createdAtEpochMs = nowMs,
            updatedAtEpochMs = nowMs,
        )
        val initialCycle = ProductionCycle(
            id = cycleId,
            establishmentId = estId,
            parentCycleId = null,
            cycleKind = CropLifecyclePolicy.initialCycleKind(strategy),
            cycleNumber = 1,
            title = initialCycleTitle.trim(),
            startedAtEpochMs = nowMs,
            status = CycleStatus.ACTIVE,
            createdAtEpochMs = nowMs,
            updatedAtEpochMs = nowMs,
        )
        return database.transactionRunner.runInTransaction {
            val estRes = database.farmStore.upsertEstablishment(establishment)
            if (estRes.isError) return@runInTransaction AppResult.Error((estRes as AppResult.Error).error, estRes.cause)
            val cycRes = database.farmStore.upsertCycle(initialCycle)
            if (cycRes.isError) return@runInTransaction AppResult.Error((cycRes as AppResult.Error).error, cycRes.cause)
            enqueueOp("crop_establishment", estId, SyncOperationType.CREATE, establishment.variety, nowMs)
            enqueueOp("production_cycle", cycleId, SyncOperationType.CREATE, initialCycle.title, nowMs)
            AppResult.Success(establishment to initialCycle)
        }
    }

    suspend fun startNextCycle(
        establishment: CropEstablishment,
        existingCycles: List<ProductionCycle>,
        title: String,
        nowMs: Long,
    ): AppResult<ProductionCycle> {
        val (nextKind, nextNum) = CropLifecyclePolicy.nextCycleSpec(establishment.lifecycleStrategy, existingCycles)
        val parentCycle = existingCycles.maxWithOrNull(
            compareBy<ProductionCycle> { it.startedAtEpochMs }.thenBy { it.cycleNumber },
        )
        val newCycleId = newId("cyc", nowMs)
        val newCycle = ProductionCycle(
            id = newCycleId,
            establishmentId = establishment.id,
            parentCycleId = parentCycle?.id,
            cycleKind = nextKind,
            cycleNumber = nextNum,
            title = title.trim(),
            startedAtEpochMs = nowMs,
            status = CycleStatus.ACTIVE,
            createdAtEpochMs = nowMs,
            updatedAtEpochMs = nowMs,
        )
        return database.transactionRunner.runInTransaction {
            if (parentCycle != null && parentCycle.status == CycleStatus.ACTIVE) {
                database.farmStore.updateCycleStatus(parentCycle.id, CycleStatus.COMPLETED, nowMs, nowMs)
            }
            val res = database.farmStore.upsertCycle(newCycle)
            if (res.isError) return@runInTransaction AppResult.Error((res as AppResult.Error).error, res.cause)
            enqueueOp("production_cycle", newCycleId, SyncOperationType.CREATE, newCycle.title, nowMs)
            AppResult.Success(newCycle)
        }
    }

    suspend fun completeCycle(
        establishment: CropEstablishment,
        cycleId: String,
        nowMs: Long,
    ): AppResult<Unit> = database.transactionRunner.runInTransaction {
        val res = database.farmStore.updateCycleStatus(cycleId, CycleStatus.COMPLETED, nowMs, nowMs)
        if (res.isError) return@runInTransaction res
        if (CropLifecyclePolicy.completesEstablishmentWhenCycleEnds(establishment.lifecycleStrategy)) {
            database.farmStore.updateEstablishmentStatus(establishment.id, EstablishmentStatus.COMPLETED, nowMs)
        }
        enqueueOp("production_cycle", cycleId, SyncOperationType.UPDATE, """{"status":"COMPLETED"}""", nowMs)
        AppResult.Success(Unit)
    }

    suspend fun addRecord(record: FarmRecord): AppResult<Unit> =
        database.transactionRunner.runInTransaction {
            val res = database.farmStore.insertRecord(record)
            if (res.isSuccess) {
                enqueueOp("farm_record", record.id, SyncOperationType.CREATE, record.title, record.createdAtEpochMs)
            }
            res
        }

    suspend fun compareSeasons(
        establishment: CropEstablishment,
        selectedCycles: List<ProductionCycle>,
    ): AppResult<ComparisonResult> {
        val recordsRes = database.farmStore.getRecordsForCycles(selectedCycles.map { it.id })
        return when (recordsRes) {
            is AppResult.Error -> recordsRes
            is AppResult.Success -> AppResult.Success(
                SeasonComparisonEngine.compare(
                    establishment = establishment,
                    selectedCycles = selectedCycles,
                    recordsByCycleId = recordsRes.data,
                )
            )
        }
    }

    suspend fun saveCustomCrop(cropName: String): AppResult<Unit> {
        val trimmed = cropName.trim()
        if (trimmed.isEmpty()) return AppResult.Success(Unit)
        val existing = getCustomCropsSnapshot()
        if (existing.any { it.equals(trimmed, ignoreCase = true) }) return AppResult.Success(Unit)
        val updated = (existing + trimmed).joinToString("\n")
        return database.metadataStore.put(KEY_CUSTOM_CROPS, updated)
    }

    suspend fun getCustomCropsSnapshot(): List<String> {
        val raw = database.metadataStore.get(KEY_CUSTOM_CROPS).getOrNull().orEmpty()
        return raw.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
    }

    suspend fun saveCustomVariety(cropKey: String, varietyName: String): AppResult<Unit> {
        val trimmed = varietyName.trim()
        if (trimmed.isEmpty()) return AppResult.Success(Unit)
        val key = "$KEY_CUSTOM_VARIETIES_PREFIX${cropKey.lowercase()}"
        val existing = getCustomVarietiesSnapshot(cropKey)
        if (existing.any { it.equals(trimmed, ignoreCase = true) }) return AppResult.Success(Unit)
        val updated = (existing + trimmed).joinToString("\n")
        return database.metadataStore.put(key, updated)
    }

    suspend fun getCustomVarietiesSnapshot(cropKey: String): List<String> {
        val key = "$KEY_CUSTOM_VARIETIES_PREFIX${cropKey.lowercase()}"
        val raw = database.metadataStore.get(key).getOrNull().orEmpty()
        return raw.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
    }

    private suspend fun enqueueOp(
        entityType: String,
        entityId: String,
        opType: SyncOperationType,
        summary: String,
        nowMs: Long,
    ) {
        database.pendingOperationStore.enqueue(
            PendingOperation(
                id = "${entityType}_${entityId}_${opType.name}",
                entityType = entityType,
                entityId = entityId,
                operationType = opType,
                payloadJson = summary,
                createdAtEpochMs = nowMs,
            )
        )
    }

    private companion object {
        const val KEY_CUSTOM_CROPS = "farm_custom_crops"
        const val KEY_CUSTOM_VARIETIES_PREFIX = "farm_custom_varieties_"
    }
}
