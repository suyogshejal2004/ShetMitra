package com.suyogshejal.shetmitra.core.database

import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.features.farm.domain.CropEstablishment
import com.suyogshejal.shetmitra.features.farm.domain.CycleStatus
import com.suyogshejal.shetmitra.features.farm.domain.EstablishmentStatus
import com.suyogshejal.shetmitra.features.farm.domain.Farm
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecord
import com.suyogshejal.shetmitra.features.farm.domain.LandPlot
import com.suyogshejal.shetmitra.features.farm.domain.ProductionCycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface FarmStore {
    fun observeFarms(includeArchived: Boolean = false): Flow<List<Farm>>
    suspend fun upsertFarm(farm: Farm): AppResult<Unit>
    suspend fun setFarmArchived(farmId: String, archived: Boolean, updatedAtEpochMs: Long): AppResult<Unit>

    fun observePlots(farmId: String): Flow<List<LandPlot>>
    suspend fun upsertPlot(plot: LandPlot): AppResult<Unit>

    fun observeEstablishments(farmId: String): Flow<List<CropEstablishment>>
    suspend fun upsertEstablishment(establishment: CropEstablishment): AppResult<Unit>
    suspend fun updateEstablishmentStatus(
        establishmentId: String,
        status: EstablishmentStatus,
        updatedAtEpochMs: Long,
    ): AppResult<Unit>

    fun observeCycles(establishmentId: String): Flow<List<ProductionCycle>>
    suspend fun upsertCycle(cycle: ProductionCycle): AppResult<Unit>
    suspend fun updateCycleStatus(
        cycleId: String,
        status: CycleStatus,
        endedAtEpochMs: Long?,
        updatedAtEpochMs: Long,
    ): AppResult<Unit>

    fun observeRecords(cycleId: String): Flow<List<FarmRecord>>
    suspend fun getRecordsForCycles(cycleIds: List<String>): AppResult<Map<String, List<FarmRecord>>>
    suspend fun insertRecord(record: FarmRecord): AppResult<Unit>
}

class InMemoryFarmStore : FarmStore {
    private val mutex = Mutex()
    private val farms = MutableStateFlow<List<Farm>>(emptyList())
    private val plots = MutableStateFlow<List<LandPlot>>(emptyList())
    private val establishments = MutableStateFlow<List<CropEstablishment>>(emptyList())
    private val cycles = MutableStateFlow<List<ProductionCycle>>(emptyList())
    private val records = MutableStateFlow<List<FarmRecord>>(emptyList())

    override fun observeFarms(includeArchived: Boolean): Flow<List<Farm>> =
        farms.map { list ->
            list.filter { includeArchived || !it.isArchived }
                .sortedByDescending { it.updatedAtEpochMs }
        }

    override suspend fun upsertFarm(farm: Farm): AppResult<Unit> = mutex.withLock {
        farms.value = farms.value.filterNot { it.id == farm.id } + farm
        AppResult.Success(Unit)
    }

    override suspend fun setFarmArchived(farmId: String, archived: Boolean, updatedAtEpochMs: Long): AppResult<Unit> = mutex.withLock {
        farms.value = farms.value.map {
            if (it.id == farmId) it.copy(isArchived = archived, updatedAtEpochMs = updatedAtEpochMs) else it
        }
        AppResult.Success(Unit)
    }

    override fun observePlots(farmId: String): Flow<List<LandPlot>> =
        plots.map { list -> list.filter { it.farmId == farmId && !it.isArchived } }

    override suspend fun upsertPlot(plot: LandPlot): AppResult<Unit> = mutex.withLock {
        plots.value = plots.value.filterNot { it.id == plot.id } + plot
        AppResult.Success(Unit)
    }

    override fun observeEstablishments(farmId: String): Flow<List<CropEstablishment>> =
        establishments.map { list -> list.filter { it.farmId == farmId } }

    override suspend fun upsertEstablishment(establishment: CropEstablishment): AppResult<Unit> = mutex.withLock {
        establishments.value = establishments.value.filterNot { it.id == establishment.id } + establishment
        AppResult.Success(Unit)
    }

    override suspend fun updateEstablishmentStatus(
        establishmentId: String,
        status: EstablishmentStatus,
        updatedAtEpochMs: Long,
    ): AppResult<Unit> = mutex.withLock {
        establishments.value = establishments.value.map {
            if (it.id == establishmentId) it.copy(status = status, updatedAtEpochMs = updatedAtEpochMs) else it
        }
        AppResult.Success(Unit)
    }

    override fun observeCycles(establishmentId: String): Flow<List<ProductionCycle>> =
        cycles.map { list ->
            list.filter { it.establishmentId == establishmentId }.sortedByDescending { it.cycleNumber }
        }

    override suspend fun upsertCycle(cycle: ProductionCycle): AppResult<Unit> = mutex.withLock {
        cycles.value = cycles.value.filterNot { it.id == cycle.id } + cycle
        AppResult.Success(Unit)
    }

    override suspend fun updateCycleStatus(
        cycleId: String,
        status: CycleStatus,
        endedAtEpochMs: Long?,
        updatedAtEpochMs: Long,
    ): AppResult<Unit> = mutex.withLock {
        cycles.value = cycles.value.map {
            if (it.id == cycleId) it.copy(status = status, endedAtEpochMs = endedAtEpochMs, updatedAtEpochMs = updatedAtEpochMs) else it
        }
        AppResult.Success(Unit)
    }

    override fun observeRecords(cycleId: String): Flow<List<FarmRecord>> =
        records.map { list ->
            list.filter { it.cycleId == cycleId }.sortedByDescending { it.occurredAtEpochMs }
        }

    override suspend fun getRecordsForCycles(cycleIds: List<String>): AppResult<Map<String, List<FarmRecord>>> = mutex.withLock {
        val set = cycleIds.toSet()
        AppResult.Success(records.value.filter { it.cycleId in set }.groupBy { it.cycleId })
    }

    override suspend fun insertRecord(record: FarmRecord): AppResult<Unit> = mutex.withLock {
        records.value = records.value.filterNot { it.id == record.id } + record
        AppResult.Success(Unit)
    }
}
