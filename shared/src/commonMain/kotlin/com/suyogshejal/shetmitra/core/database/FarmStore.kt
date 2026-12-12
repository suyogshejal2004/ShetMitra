package com.suyogshejal.shetmitra.core.database

import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.features.farm.domain.CropEstablishment
import com.suyogshejal.shetmitra.features.farm.domain.CropObservation
import com.suyogshejal.shetmitra.features.farm.domain.CropProgressPhoto
import com.suyogshejal.shetmitra.features.farm.domain.CycleStatus
import com.suyogshejal.shetmitra.features.farm.domain.EstablishmentStatus
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseSession
import com.suyogshejal.shetmitra.features.farm.domain.Farm
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecord
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerSession
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationSession
import com.suyogshejal.shetmitra.features.farm.domain.LandPlot
import com.suyogshejal.shetmitra.features.farm.domain.ProductionCycle
import com.suyogshejal.shetmitra.features.farm.domain.SpraySession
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
    suspend fun upsertRecordBySourceSession(record: FarmRecord): AppResult<Unit>
    suspend fun deleteRecordsBySourceSession(sourceSessionId: String): AppResult<Unit>

    fun observeProgressPhotos(cycleId: String): Flow<List<CropProgressPhoto>>
    suspend fun upsertProgressPhoto(photo: CropProgressPhoto): AppResult<Unit>
    suspend fun deleteProgressPhoto(photoId: String): AppResult<Unit>

    fun observeFertilizerSessions(cycleId: String): Flow<List<FertilizerSession>>
    suspend fun upsertFertilizerSession(session: FertilizerSession): AppResult<Unit>
    suspend fun deleteFertilizerSession(sessionId: String): AppResult<Unit>
    suspend fun getRecentFertilizerProductNames(limit: Int = 10): List<String>

    fun observeSpraySessions(cycleId: String): Flow<List<SpraySession>>
    suspend fun upsertSpraySession(session: SpraySession): AppResult<Unit>
    suspend fun deleteSpraySession(sessionId: String): AppResult<Unit>
    suspend fun getRecentSprayProductNames(limit: Int = 10): List<String>

    fun observeObservations(cycleId: String): Flow<List<CropObservation>>
    suspend fun upsertObservation(observation: CropObservation): AppResult<Unit>
    suspend fun deleteObservation(observationId: String): AppResult<Unit>

    fun observeIrrigationSessions(cycleId: String): Flow<List<IrrigationSession>>
    suspend fun upsertIrrigationSession(session: IrrigationSession): AppResult<Unit>
    suspend fun deleteIrrigationSession(sessionId: String): AppResult<Unit>

    fun observeExpenseSessionsByFarm(farmId: String): Flow<List<ExpenseSession>>
    fun observeExpenseSessionsByCycle(cycleId: String): Flow<List<ExpenseSession>>
    suspend fun upsertExpenseSession(session: ExpenseSession): AppResult<Unit>
    suspend fun deleteExpenseSession(sessionId: String): AppResult<Unit>
}

class InMemoryFarmStore : FarmStore {
    private val mutex = Mutex()
    private val farms = MutableStateFlow<List<Farm>>(emptyList())
    private val plots = MutableStateFlow<List<LandPlot>>(emptyList())
    private val establishments = MutableStateFlow<List<CropEstablishment>>(emptyList())
    private val cycles = MutableStateFlow<List<ProductionCycle>>(emptyList())
    private val records = MutableStateFlow<List<FarmRecord>>(emptyList())
    private val photos = MutableStateFlow<List<CropProgressPhoto>>(emptyList())
    private val fertilizers = MutableStateFlow<List<FertilizerSession>>(emptyList())
    private val sprays = MutableStateFlow<List<SpraySession>>(emptyList())
    private val observations = MutableStateFlow<List<CropObservation>>(emptyList())
    private val irrigations = MutableStateFlow<List<IrrigationSession>>(emptyList())
    private val expenses = MutableStateFlow<List<ExpenseSession>>(emptyList())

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

    override suspend fun upsertRecordBySourceSession(record: FarmRecord): AppResult<Unit> = mutex.withLock {
        val sid = record.sourceSessionId
        records.value = if (sid != null) {
            records.value.filterNot { it.sourceSessionId == sid || it.id == record.id } + record
        } else {
            records.value.filterNot { it.id == record.id } + record
        }
        AppResult.Success(Unit)
    }

    override suspend fun deleteRecordsBySourceSession(sourceSessionId: String): AppResult<Unit> = mutex.withLock {
        records.value = records.value.filterNot { it.sourceSessionId == sourceSessionId }
        AppResult.Success(Unit)
    }

    override fun observeProgressPhotos(cycleId: String): Flow<List<CropProgressPhoto>> =
        photos.map { list -> list.filter { it.cycleId == cycleId }.sortedByDescending { it.photoDateEpochMs } }

    override suspend fun upsertProgressPhoto(photo: CropProgressPhoto): AppResult<Unit> = mutex.withLock {
        photos.value = photos.value.filterNot { it.id == photo.id } + photo
        AppResult.Success(Unit)
    }

    override suspend fun deleteProgressPhoto(photoId: String): AppResult<Unit> = mutex.withLock {
        photos.value = photos.value.filterNot { it.id == photoId }
        AppResult.Success(Unit)
    }

    override fun observeFertilizerSessions(cycleId: String): Flow<List<FertilizerSession>> =
        fertilizers.map { list -> list.filter { it.cycleId == cycleId }.sortedByDescending { it.appliedAtEpochMs } }

    override suspend fun upsertFertilizerSession(session: FertilizerSession): AppResult<Unit> = mutex.withLock {
        fertilizers.value = fertilizers.value.filterNot { it.id == session.id } + session
        AppResult.Success(Unit)
    }

    override suspend fun deleteFertilizerSession(sessionId: String): AppResult<Unit> = mutex.withLock {
        fertilizers.value = fertilizers.value.filterNot { it.id == sessionId }
        AppResult.Success(Unit)
    }

    override suspend fun getRecentFertilizerProductNames(limit: Int): List<String> = mutex.withLock {
        fertilizers.value
            .sortedByDescending { it.appliedAtEpochMs }
            .flatMap { it.products }
            .map { it.productName.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(limit)
    }

    override fun observeSpraySessions(cycleId: String): Flow<List<SpraySession>> =
        sprays.map { list -> list.filter { it.cycleId == cycleId }.sortedByDescending { it.appliedAtEpochMs } }

    override suspend fun upsertSpraySession(session: SpraySession): AppResult<Unit> = mutex.withLock {
        sprays.value = sprays.value.filterNot { it.id == session.id } + session
        AppResult.Success(Unit)
    }

    override suspend fun deleteSpraySession(sessionId: String): AppResult<Unit> = mutex.withLock {
        sprays.value = sprays.value.filterNot { it.id == sessionId }
        AppResult.Success(Unit)
    }

    override suspend fun getRecentSprayProductNames(limit: Int): List<String> = mutex.withLock {
        sprays.value
            .sortedByDescending { it.appliedAtEpochMs }
            .flatMap { it.products }
            .map { it.productName.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(limit)
    }

    override fun observeObservations(cycleId: String): Flow<List<CropObservation>> =
        observations.map { list -> list.filter { it.cycleId == cycleId }.sortedByDescending { it.observedAtEpochMs } }

    override suspend fun upsertObservation(observation: CropObservation): AppResult<Unit> = mutex.withLock {
        observations.value = observations.value.filterNot { it.id == observation.id } + observation
        AppResult.Success(Unit)
    }

    override suspend fun deleteObservation(observationId: String): AppResult<Unit> = mutex.withLock {
        observations.value = observations.value.filterNot { it.id == observationId }
        AppResult.Success(Unit)
    }

    override fun observeIrrigationSessions(cycleId: String): Flow<List<IrrigationSession>> =
        irrigations.map { list -> list.filter { it.cycleId == cycleId }.sortedByDescending { it.irrigatedAtEpochMs } }

    override suspend fun upsertIrrigationSession(session: IrrigationSession): AppResult<Unit> = mutex.withLock {
        irrigations.value = irrigations.value.filterNot { it.id == session.id } + session
        AppResult.Success(Unit)
    }

    override suspend fun deleteIrrigationSession(sessionId: String): AppResult<Unit> = mutex.withLock {
        irrigations.value = irrigations.value.filterNot { it.id == sessionId }
        AppResult.Success(Unit)
    }

    override fun observeExpenseSessionsByFarm(farmId: String): Flow<List<ExpenseSession>> =
        expenses.map { list -> list.filter { it.farmId == farmId }.sortedByDescending { it.occurredAtEpochMs } }

    override fun observeExpenseSessionsByCycle(cycleId: String): Flow<List<ExpenseSession>> =
        expenses.map { list -> list.filter { it.cycleId == cycleId }.sortedByDescending { it.occurredAtEpochMs } }

    override suspend fun upsertExpenseSession(session: ExpenseSession): AppResult<Unit> = mutex.withLock {
        expenses.value = expenses.value.filterNot { it.id == session.id } + session
        AppResult.Success(Unit)
    }

    override suspend fun deleteExpenseSession(sessionId: String): AppResult<Unit> = mutex.withLock {
        expenses.value = expenses.value.filterNot { it.id == sessionId }
        AppResult.Success(Unit)
    }
}
