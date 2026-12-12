package com.suyogshejal.shetmitra.features.farm.ui

import com.suyogshejal.shetmitra.core.common.AppError
import com.suyogshejal.shetmitra.core.common.AppResult
import com.suyogshejal.shetmitra.core.common.BaseViewModel
import com.suyogshejal.shetmitra.core.common.DispatcherProvider
import com.suyogshejal.shetmitra.core.common.createDispatcherProvider
import com.suyogshejal.shetmitra.features.farm.data.FarmRepository
import com.suyogshejal.shetmitra.features.farm.domain.ApplicationMethod
import com.suyogshejal.shetmitra.features.farm.domain.AreaUnit
import com.suyogshejal.shetmitra.features.farm.domain.ComparisonResult
import com.suyogshejal.shetmitra.features.farm.domain.CropEstablishment
import com.suyogshejal.shetmitra.features.farm.domain.CropObservation
import com.suyogshejal.shetmitra.features.farm.domain.CropProgressPhoto
import com.suyogshejal.shetmitra.features.farm.domain.CropStage
import com.suyogshejal.shetmitra.features.farm.domain.CropType
import com.suyogshejal.shetmitra.features.farm.domain.CycleStatus
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseCategory
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseSession
import com.suyogshejal.shetmitra.features.farm.domain.Farm
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecord
import com.suyogshejal.shetmitra.features.farm.domain.FarmRecordType
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerSession
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationDurationUnit
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationMethod
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationSession
import com.suyogshejal.shetmitra.features.farm.domain.LandPlot
import com.suyogshejal.shetmitra.features.farm.domain.ObservationCategory
import com.suyogshejal.shetmitra.features.farm.domain.ObservationSeverity
import com.suyogshejal.shetmitra.features.farm.domain.ObservationStatus
import com.suyogshejal.shetmitra.features.farm.domain.PhotoCategory
import com.suyogshejal.shetmitra.features.farm.domain.ProductionCycle
import com.suyogshejal.shetmitra.features.farm.domain.SprayProductEntry
import com.suyogshejal.shetmitra.features.farm.domain.SprayPurpose
import com.suyogshejal.shetmitra.features.farm.domain.SpraySession
import com.suyogshejal.shetmitra.features.farm.domain.WaterSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class FarmUiState(
    val includeArchivedFarms: Boolean = false,
    val farms: List<Farm> = emptyList(),
    val selectedFarmId: String? = null,
    val plots: List<LandPlot> = emptyList(),
    val establishments: List<CropEstablishment> = emptyList(),
    val selectedEstablishmentId: String? = null,
    val cycles: List<ProductionCycle> = emptyList(),
    val selectedCycleId: String? = null,
    val records: List<FarmRecord> = emptyList(),
    val progressPhotos: List<CropProgressPhoto> = emptyList(),
    val fertilizerSessions: List<FertilizerSession> = emptyList(),
    val spraySessions: List<SpraySession> = emptyList(),
    val irrigationSessions: List<IrrigationSession> = emptyList(),
    val expenseSessions: List<ExpenseSession> = emptyList(),
    val farmExpenseSessions: List<ExpenseSession> = emptyList(),
    val observations: List<CropObservation> = emptyList(),
    val recentFertilizerProducts: List<String> = emptyList(),
    val recentSprayProducts: List<String> = emptyList(),
    val comparisonSelectedCycleIds: Set<String> = emptySet(),
    val comparisonResult: ComparisonResult? = null,
    val isSubmitting: Boolean = false,
    val error: AppError? = null,
    val customCrops: List<String> = emptyList(),
    val customVarietiesByCrop: Map<String, List<String>> = emptyMap(),
    val wizardSavedEstablishmentId: String? = null,
    val farmSetupSkipped: Boolean = false,
    val editingFertilizerSession: FertilizerSession? = null,
    val editingSpraySession: SpraySession? = null,
    val editingIrrigationSession: IrrigationSession? = null,
    val editingExpenseSession: ExpenseSession? = null,
    val expenseDefaultCropScoped: Boolean = true,
    val currencyCode: String = "INR",
) {
    val selectedFarm: Farm? get() = farms.firstOrNull { it.id == selectedFarmId }
    val selectedEstablishment: CropEstablishment? get() = establishments.firstOrNull { it.id == selectedEstablishmentId }
    val selectedCycle: ProductionCycle? get() = cycles.firstOrNull { it.id == selectedCycleId }
}

sealed interface FarmUiEvent {
    data class SetIncludeArchivedFarms(val include: Boolean) : FarmUiEvent
    data class SelectFarm(val farmId: String) : FarmUiEvent
    data class SaveFarm(
        val existingId: String? = null,
        val ownerUid: String?,
        val name: String,
        val location: String,
        val totalArea: Double,
        val areaUnit: AreaUnit,
        val notes: String = "",
    ) : FarmUiEvent
    data class SetFarmArchived(val farmId: String, val archived: Boolean) : FarmUiEvent
    data class SavePlot(
        val existingId: String? = null,
        val farmId: String,
        val name: String,
        val area: Double,
        val areaUnit: AreaUnit,
        val soilType: String = "",
        val notes: String = "",
    ) : FarmUiEvent
    data class CreateEstablishment(
        val farmId: String,
        val plotId: String,
        val cropType: CropType,
        val variety: String,
        val cultivationArea: Double,
        val areaUnit: AreaUnit,
        val initialCycleTitle: String,
        val notes: String = "",
    ) : FarmUiEvent
    data class SelectEstablishment(val establishmentId: String) : FarmUiEvent
    data class SelectCycle(val cycleId: String) : FarmUiEvent
    data class StartNextCycle(val title: String) : FarmUiEvent
    data class CompleteCycle(val cycleId: String) : FarmUiEvent
    data class AddRecord(
        val recordType: FarmRecordType,
        val title: String,
        val notes: String = "",
        val amount: Double? = null,
        val quantity: Double? = null,
        val unit: String? = null,
        val harvestKg: Double? = null,
        val unitPrice: Double? = null,
        val labourCount: Int? = null,
        val wageAmount: Double? = null,
        val photoUri: String? = null,
    ) : FarmUiEvent
    data class ToggleComparisonCycle(val cycleId: String) : FarmUiEvent
    data object RunComparison : FarmUiEvent
    data object ClearError : FarmUiEvent
    data object SkipFarmSetup : FarmUiEvent
    data object ResetWizardState : FarmUiEvent
    data class LoadCustomVarieties(val cropKey: String) : FarmUiEvent
    data class SubmitCropWizard(
        val ownerUid: String?,
        val defaultFarmName: String,
        val defaultPlotName: String,
        val cropType: CropType,
        val cropCatalogId: String,
        val cropName: String,
        val isCustomCrop: Boolean,
        val variety: String,
        val isCustomVariety: Boolean,
        val cultivationArea: Double,
        val areaUnit: AreaUnit,
        val plantedAtEpochMs: Long,
        val initialCycleTitle: String,
    ) : FarmUiEvent
    data class SaveProgressPhoto(
        val existingId: String? = null,
        val localFilePath: String,
        val photoDateEpochMs: Long,
        val cropStage: CropStage,
        val category: PhotoCategory,
        val notes: String = "",
        val observationId: String? = null,
    ) : FarmUiEvent
    data class DeleteProgressPhoto(val photoId: String) : FarmUiEvent
    data class SaveFertilizerSession(
        val existingId: String? = null,
        val appliedAtEpochMs: Long,
        val appliedArea: Double,
        val areaUnit: AreaUnit,
        val applicationMethod: ApplicationMethod,
        val notes: String = "",
        val products: List<FertilizerProductEntry>,
        val productCostTotal: Double? = null,
        val labourCost: Double? = null,
        val otherCost: Double? = null,
        val photoUri: String? = null,
    ) : FarmUiEvent
    data class DeleteFertilizerSession(val sessionId: String) : FarmUiEvent
    data class SaveSpraySession(
        val existingId: String? = null,
        val appliedAtEpochMs: Long,
        val purpose: SprayPurpose,
        val targetName: String = "",
        val linkedObservationId: String? = null,
        val waterVolumeLiters: Double? = null,
        val appliedArea: Double,
        val areaUnit: AreaUnit,
        val applicationMethod: ApplicationMethod,
        val preHarvestIntervalDays: Int? = null,
        val reEntryIntervalHours: Int? = null,
        val labelReference: String = "",
        val safetyNotes: String = "",
        val products: List<SprayProductEntry>,
        val productCostTotal: Double? = null,
        val labourCost: Double? = null,
        val otherCost: Double? = null,
        val photoUri: String? = null,
    ) : FarmUiEvent
    data class DeleteSpraySession(val sessionId: String) : FarmUiEvent
    data class SaveObservation(
        val existingId: String? = null,
        val observedAtEpochMs: Long,
        val category: ObservationCategory,
        val title: String,
        val description: String = "",
        val severity: ObservationSeverity? = null,
        val status: ObservationStatus = ObservationStatus.OPEN,
        val photoUri: String? = null,
    ) : FarmUiEvent
    data class DeleteObservation(val observationId: String) : FarmUiEvent
    data class SetEditingFertilizerSession(val session: FertilizerSession?) : FarmUiEvent
    data class SetEditingSpraySession(val session: SpraySession?) : FarmUiEvent
    data class SaveIrrigationSession(
        val existingId: String? = null,
        val irrigatedAtEpochMs: Long,
        val method: IrrigationMethod,
        val customMethod: String = "",
        val waterSource: WaterSource,
        val customWaterSource: String = "",
        val durationValue: Double,
        val durationUnit: IrrigationDurationUnit,
        val irrigatedArea: Double,
        val areaUnit: AreaUnit,
        val expense: Double? = null,
        val notes: String = "",
        val photoUri: String? = null,
    ) : FarmUiEvent
    data class DeleteIrrigationSession(val sessionId: String) : FarmUiEvent
    data class SetEditingIrrigationSession(val session: IrrigationSession?) : FarmUiEvent
    data class SaveExpenseSession(
        val existingId: String? = null,
        val cropScoped: Boolean = true,
        val occurredAtEpochMs: Long,
        val category: ExpenseCategory,
        val customCategory: String = "",
        val amount: Double,
        val notes: String = "",
        val photoUri: String? = null,
    ) : FarmUiEvent
    data class DeleteExpenseSession(val sessionId: String) : FarmUiEvent
    data class SetEditingExpenseSession(
        val session: ExpenseSession?,
        val cropScoped: Boolean = true,
    ) : FarmUiEvent
}

sealed interface FarmUiEffect {
    data object Saved : FarmUiEffect
}

class FarmViewModel(
    private val repository: FarmRepository,
    dispatchers: DispatcherProvider = createDispatcherProvider(),
) : BaseViewModel<FarmUiState, FarmUiEvent, FarmUiEffect>(
    initialState = FarmUiState(),
    dispatchers = dispatchers,
) {
    private var farmsJob: Job? = null
    private var farmDetailJob: Job? = null
    private var establishmentsJob: Job? = null
    private var cyclesJob: Job? = null
    private var recordsJob: Job? = null
    private var photosJob: Job? = null
    private var fertJob: Job? = null
    private var sprayJob: Job? = null
    private var irrigationJob: Job? = null
    private var expenseCycleJob: Job? = null
    private var expenseFarmJob: Job? = null
    private var obsJob: Job? = null

    init {
        observeFarms(includeArchived = false)
        loadCustomCrops()
    }

    override fun onEvent(event: FarmUiEvent) {
        when (event) {
            is FarmUiEvent.SetIncludeArchivedFarms -> {
                updateState { copy(includeArchivedFarms = event.include) }
                observeFarms(event.include)
            }
            is FarmUiEvent.SelectFarm -> selectFarm(event.farmId)
            is FarmUiEvent.SaveFarm -> saveFarm(event)
            is FarmUiEvent.SetFarmArchived -> setFarmArchived(event.farmId, event.archived)
            is FarmUiEvent.SavePlot -> savePlot(event)
            is FarmUiEvent.CreateEstablishment -> createEstablishment(event)
            is FarmUiEvent.SelectEstablishment -> selectEstablishment(event.establishmentId)
            is FarmUiEvent.SelectCycle -> selectCycle(event.cycleId)
            is FarmUiEvent.StartNextCycle -> startNextCycle(event.title)
            is FarmUiEvent.CompleteCycle -> completeCycle(event.cycleId)
            is FarmUiEvent.AddRecord -> addRecord(event)
            is FarmUiEvent.ToggleComparisonCycle -> toggleComparisonCycle(event.cycleId)
            FarmUiEvent.RunComparison -> runComparison()
            FarmUiEvent.ClearError -> updateState { copy(error = null) }
            FarmUiEvent.SkipFarmSetup -> updateState { copy(farmSetupSkipped = true) }
            FarmUiEvent.ResetWizardState -> updateState { copy(wizardSavedEstablishmentId = null, error = null) }
            is FarmUiEvent.LoadCustomVarieties -> loadCustomVarieties(event.cropKey)
            is FarmUiEvent.SubmitCropWizard -> submitCropWizard(event)
            is FarmUiEvent.SaveProgressPhoto -> saveProgressPhoto(event)
            is FarmUiEvent.DeleteProgressPhoto -> deleteProgressPhoto(event.photoId)
            is FarmUiEvent.SaveFertilizerSession -> saveFertilizerSession(event)
            is FarmUiEvent.DeleteFertilizerSession -> deleteFertilizerSession(event.sessionId)
            is FarmUiEvent.SaveSpraySession -> saveSpraySession(event)
            is FarmUiEvent.DeleteSpraySession -> deleteSpraySession(event.sessionId)
            is FarmUiEvent.SaveObservation -> saveObservation(event)
            is FarmUiEvent.DeleteObservation -> deleteObservation(event.observationId)
            is FarmUiEvent.SetEditingFertilizerSession -> updateState { copy(editingFertilizerSession = event.session) }
            is FarmUiEvent.SetEditingSpraySession -> updateState { copy(editingSpraySession = event.session) }
            is FarmUiEvent.SaveIrrigationSession -> saveIrrigationSession(event)
            is FarmUiEvent.DeleteIrrigationSession -> deleteIrrigationSession(event.sessionId)
            is FarmUiEvent.SetEditingIrrigationSession -> updateState { copy(editingIrrigationSession = event.session) }
            is FarmUiEvent.SaveExpenseSession -> saveExpenseSession(event)
            is FarmUiEvent.DeleteExpenseSession -> deleteExpenseSession(event.sessionId)
            is FarmUiEvent.SetEditingExpenseSession -> updateState {
                copy(editingExpenseSession = event.session, expenseDefaultCropScoped = event.cropScoped)
            }
        }
    }

    private fun observeFarms(includeArchived: Boolean) {
        farmsJob?.cancel()
        farmsJob = launchSafely(
            onError = { err -> updateState { copy(error = err) } },
        ) {
            repository.observeFarms(includeArchived).collectLatest { farms ->
                val currentId = state.value.selectedFarmId
                updateState { copy(farms = farms) }
                if (currentId == null && farms.isNotEmpty()) {
                    selectFarm(farms.first().id)
                }
            }
        }
    }

    private fun selectFarm(farmId: String) {
        updateState {
            copy(
                selectedFarmId = farmId,
                plots = emptyList(),
                establishments = emptyList(),
                selectedEstablishmentId = null,
                cycles = emptyList(),
                selectedCycleId = null,
                records = emptyList(),
                comparisonSelectedCycleIds = emptySet(),
                comparisonResult = null,
            )
        }
        farmDetailJob?.cancel()
        farmDetailJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observePlots(farmId).collectLatest { plots ->
                updateState { copy(plots = plots) }
            }
        }
        establishmentsJob?.cancel()
        establishmentsJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observeEstablishments(farmId).collectLatest { establishments ->
                updateState { copy(establishments = establishments) }
            }
        }
        expenseFarmJob?.cancel()
        expenseFarmJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observeExpenseSessionsByFarm(farmId).collectLatest { list ->
                updateState { copy(farmExpenseSessions = list) }
            }
        }
    }

    private fun selectEstablishment(establishmentId: String) {
        updateState {
            copy(
                selectedEstablishmentId = establishmentId,
                cycles = emptyList(),
                selectedCycleId = null,
                records = emptyList(),
                comparisonSelectedCycleIds = emptySet(),
                comparisonResult = null,
            )
        }
        cyclesJob?.cancel()
        cyclesJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observeCycles(establishmentId).collectLatest { cycles ->
                val currentSelected = state.value.selectedCycleId
                val nextSelected = when {
                    currentSelected != null && cycles.any { it.id == currentSelected } -> currentSelected
                    else -> cycles.firstOrNull { it.status == CycleStatus.ACTIVE }?.id ?: cycles.firstOrNull()?.id
                }
                val defaultComparison = if (state.value.comparisonSelectedCycleIds.isEmpty() && cycles.size >= 2) {
                    val est = state.value.selectedEstablishment
                    val eligible = if (est?.cropType == CropType.SUGARCANE) {
                        val ratoons = cycles.filter { it.cycleKind == com.suyogshejal.shetmitra.features.farm.domain.CycleKind.RATOON }
                        if (ratoons.size >= 2) ratoons else cycles
                    } else {
                        cycles
                    }
                    eligible.take(2).map { it.id }.toSet()
                } else {
                    state.value.comparisonSelectedCycleIds
                }
                updateState {
                    copy(
                        cycles = cycles,
                        selectedCycleId = nextSelected,
                        comparisonSelectedCycleIds = defaultComparison,
                    )
                }
                if (nextSelected != null && nextSelected != currentSelected) {
                    observeCycleRecords(nextSelected)
                }
            }
        }
    }

    private fun selectCycle(cycleId: String) {
        updateState { copy(selectedCycleId = cycleId) }
        observeCycleRecords(cycleId)
    }

    private fun observeCycleRecords(cycleId: String) {
        recordsJob?.cancel()
        recordsJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observeRecords(cycleId).collectLatest { records ->
                updateState { copy(records = records) }
            }
        }
        photosJob?.cancel()
        photosJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observeProgressPhotos(cycleId).collectLatest { photos ->
                updateState { copy(progressPhotos = photos) }
            }
        }
        fertJob?.cancel()
        fertJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observeFertilizerSessions(cycleId).collectLatest { list ->
                val recent = repository.getRecentFertilizerProductNames()
                updateState { copy(fertilizerSessions = list, recentFertilizerProducts = recent) }
            }
        }
        sprayJob?.cancel()
        sprayJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observeSpraySessions(cycleId).collectLatest { list ->
                val recent = repository.getRecentSprayProductNames()
                updateState { copy(spraySessions = list, recentSprayProducts = recent) }
            }
        }
        obsJob?.cancel()
        obsJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observeObservations(cycleId).collectLatest { list ->
                updateState { copy(observations = list) }
            }
        }
        irrigationJob?.cancel()
        irrigationJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observeIrrigationSessions(cycleId).collectLatest { list ->
                updateState { copy(irrigationSessions = list) }
            }
        }
        expenseCycleJob?.cancel()
        expenseCycleJob = launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            repository.observeExpenseSessionsByCycle(cycleId).collectLatest { list ->
                updateState { copy(expenseSessions = list) }
            }
        }
    }

    private fun saveFarm(event: FarmUiEvent.SaveFarm) {
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.saveFarm(
                existingId = event.existingId,
                ownerUid = event.ownerUid,
                name = event.name,
                location = event.location,
                totalArea = event.totalArea,
                areaUnit = event.areaUnit,
                notes = event.notes,
                nowMs = currentEpochMillis(),
            )) {
                is AppResult.Success -> {
                    updateState { copy(isSubmitting = false, selectedFarmId = res.data.id) }
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun setFarmArchived(farmId: String, archived: Boolean) {
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.setFarmArchived(farmId, archived, currentEpochMillis())) {
                is AppResult.Success -> updateState { copy(isSubmitting = false) }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun savePlot(event: FarmUiEvent.SavePlot) {
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.savePlot(
                existingId = event.existingId,
                farmId = event.farmId,
                name = event.name,
                area = event.area,
                areaUnit = event.areaUnit,
                soilType = event.soilType,
                notes = event.notes,
                nowMs = currentEpochMillis(),
            )) {
                is AppResult.Success -> {
                    updateState { copy(isSubmitting = false) }
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun createEstablishment(event: FarmUiEvent.CreateEstablishment) {
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.createEstablishmentWithInitialCycle(
                farmId = event.farmId,
                plotId = event.plotId,
                cropType = event.cropType,
                variety = event.variety,
                cultivationArea = event.cultivationArea,
                areaUnit = event.areaUnit,
                initialCycleTitle = event.initialCycleTitle,
                notes = event.notes,
                nowMs = currentEpochMillis(),
            )) {
                is AppResult.Success -> {
                    val (est, cycle) = res.data
                    updateState {
                        copy(
                            isSubmitting = false,
                            selectedEstablishmentId = est.id,
                            selectedCycleId = cycle.id,
                        )
                    }
                    selectEstablishment(est.id)
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun startNextCycle(title: String) {
        val est = state.value.selectedEstablishment ?: return
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.startNextCycle(
                establishment = est,
                existingCycles = state.value.cycles,
                title = title,
                nowMs = currentEpochMillis(),
            )) {
                is AppResult.Success -> {
                    updateState { copy(isSubmitting = false, selectedCycleId = res.data.id) }
                    observeCycleRecords(res.data.id)
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun completeCycle(cycleId: String) {
        val est = state.value.selectedEstablishment ?: return
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.completeCycle(est, cycleId, currentEpochMillis())) {
                is AppResult.Success -> updateState { copy(isSubmitting = false) }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun addRecord(event: FarmUiEvent.AddRecord) {
        val est = state.value.selectedEstablishment ?: return
        val cycleId = state.value.selectedCycleId ?: return
        val now = currentEpochMillis()
        val record = FarmRecord(
            id = "rec_${now}_${state.value.records.size + 1}",
            establishmentId = est.id,
            cycleId = cycleId,
            plotId = est.plotId,
            recordType = event.recordType,
            title = event.title.trim(),
            notes = event.notes.trim(),
            occurredAtEpochMs = now,
            amount = event.amount,
            quantity = event.quantity,
            unit = event.unit?.trim()?.takeIf { it.isNotEmpty() },
            harvestKg = event.harvestKg,
            unitPrice = event.unitPrice,
            labourCount = event.labourCount,
            wageAmount = event.wageAmount,
            photoUri = event.photoUri?.trim()?.takeIf { it.isNotEmpty() },
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.addRecord(record)) {
                is AppResult.Success -> {
                    updateState { copy(isSubmitting = false) }
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun toggleComparisonCycle(cycleId: String) {
        updateState {
            val updated = if (cycleId in comparisonSelectedCycleIds) {
                comparisonSelectedCycleIds - cycleId
            } else {
                comparisonSelectedCycleIds + cycleId
            }
            copy(comparisonSelectedCycleIds = updated)
        }
    }

    private fun runComparison() {
        val est = state.value.selectedEstablishment ?: return
        val selected = state.value.cycles.filter { it.id in state.value.comparisonSelectedCycleIds }
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.compareSeasons(est, selected)) {
                is AppResult.Success -> updateState { copy(isSubmitting = false, comparisonResult = res.data) }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun loadCustomCrops() {
        launchSafely {
            val crops = repository.getCustomCropsSnapshot()
            updateState { copy(customCrops = crops) }
        }
    }

    private fun loadCustomVarieties(cropKey: String) {
        launchSafely {
            val varieties = repository.getCustomVarietiesSnapshot(cropKey)
            updateState {
                copy(customVarietiesByCrop = customVarietiesByCrop + (cropKey to varieties))
            }
        }
    }

    private fun submitCropWizard(event: FarmUiEvent.SubmitCropWizard) {
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            val now = currentEpochMillis()

            // Ensure a farm exists (if user skipped progressive setup)
            var farmId = state.value.selectedFarmId ?: state.value.farms.firstOrNull()?.id
            if (farmId == null) {
                val farmRes = repository.saveFarm(
                    ownerUid = event.ownerUid,
                    name = event.defaultFarmName,
                    location = "",
                    totalArea = event.cultivationArea.coerceAtLeast(1.0),
                    areaUnit = event.areaUnit,
                    nowMs = now,
                )
                when (farmRes) {
                    is AppResult.Error -> {
                        updateState { copy(isSubmitting = false, error = farmRes.error) }
                        return@launchSafely
                    }
                    is AppResult.Success -> {
                        farmId = farmRes.data.id
                        selectFarm(farmId)
                    }
                }
            }

            // Ensure a plot exists on the farm
            var plotId = state.value.plots.firstOrNull()?.id
            if (plotId == null) {
                val plotRes = repository.savePlot(
                    farmId = farmId,
                    name = event.defaultPlotName,
                    area = event.cultivationArea.coerceAtLeast(1.0),
                    areaUnit = event.areaUnit,
                    nowMs = now,
                )
                when (plotRes) {
                    is AppResult.Error -> {
                        updateState { copy(isSubmitting = false, error = plotRes.error) }
                        return@launchSafely
                    }
                    is AppResult.Success -> plotId = plotRes.data.id
                }
            }

            if (event.isCustomCrop) {
                repository.saveCustomCrop(event.cropName)
            }
            if (event.isCustomVariety && event.variety.isNotBlank()) {
                repository.saveCustomVariety(event.cropCatalogId, event.variety)
            }

            when (val res = repository.createEstablishmentWithInitialCycle(
                farmId = farmId,
                plotId = plotId,
                cropType = event.cropType,
                cropCatalogId = event.cropCatalogId,
                cropName = event.cropName,
                variety = event.variety,
                cultivationArea = event.cultivationArea,
                areaUnit = event.areaUnit,
                initialCycleTitle = event.initialCycleTitle,
                plantedAtEpochMs = event.plantedAtEpochMs,
                nowMs = now,
            )) {
                is AppResult.Success -> {
                    val (est, cycle) = res.data
                    val updatedCustomCrops = repository.getCustomCropsSnapshot()
                    val updatedCustomVars = repository.getCustomVarietiesSnapshot(event.cropCatalogId)
                    updateState {
                        copy(
                            isSubmitting = false,
                            selectedEstablishmentId = est.id,
                            selectedCycleId = cycle.id,
                            wizardSavedEstablishmentId = est.id,
                            customCrops = updatedCustomCrops,
                            customVarietiesByCrop = customVarietiesByCrop + (event.cropCatalogId to updatedCustomVars),
                        )
                    }
                    selectEstablishment(est.id)
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun saveProgressPhoto(event: FarmUiEvent.SaveProgressPhoto) {
        val est = state.value.selectedEstablishment ?: return
        val cycleId = state.value.selectedCycleId ?: return
        val now = currentEpochMillis()
        val id = event.existingId ?: "photo_${now}_${state.value.progressPhotos.size + 1}"
        val photo = CropProgressPhoto(
            id = id,
            establishmentId = est.id,
            cycleId = cycleId,
            plotId = est.plotId,
            localFilePath = event.localFilePath,
            photoDateEpochMs = event.photoDateEpochMs,
            cropStage = event.cropStage,
            category = event.category,
            notes = event.notes.trim(),
            observationId = event.observationId,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.saveProgressPhoto(photo)) {
                is AppResult.Success -> {
                    updateState { copy(isSubmitting = false) }
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun deleteProgressPhoto(photoId: String) {
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            when (val res = repository.deleteProgressPhoto(photoId, currentEpochMillis())) {
                is AppResult.Success -> Unit
                is AppResult.Error -> updateState { copy(error = res.error) }
            }
        }
    }

    private fun saveFertilizerSession(event: FarmUiEvent.SaveFertilizerSession) {
        val est = state.value.selectedEstablishment ?: return
        val cycleId = state.value.selectedCycleId ?: return
        val now = currentEpochMillis()
        val sessionId = event.existingId ?: "fert_${now}_${state.value.fertilizerSessions.size + 1}"
        val normalizedProducts = event.products.mapIndexed { idx, p ->
            p.copy(id = "fp_${sessionId}_$idx", sessionId = sessionId)
        }
        val prodTotal = event.productCostTotal ?: normalizedProducts.mapNotNull { it.productCost }.takeIf { it.isNotEmpty() }?.sum()
        val total = listOfNotNull(prodTotal, event.labourCost, event.otherCost).takeIf { it.isNotEmpty() }?.sum()
        val existing = event.existingId?.let { id -> state.value.fertilizerSessions.firstOrNull { it.id == id } }
        val session = FertilizerSession(
            id = sessionId,
            establishmentId = est.id,
            cycleId = cycleId,
            plotId = est.plotId,
            appliedAtEpochMs = event.appliedAtEpochMs,
            appliedArea = event.appliedArea,
            areaUnit = event.areaUnit,
            applicationMethod = event.applicationMethod,
            notes = event.notes.trim(),
            productCostTotal = prodTotal,
            labourCost = event.labourCost,
            otherCost = event.otherCost,
            totalExpense = total,
            photoUri = event.photoUri,
            products = normalizedProducts,
            createdAtEpochMs = existing?.createdAtEpochMs ?: now,
            updatedAtEpochMs = now,
        )
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.saveFertilizerSession(session)) {
                is AppResult.Success -> {
                    updateState { copy(isSubmitting = false) }
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun deleteFertilizerSession(sessionId: String) {
        launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            when (val res = repository.deleteFertilizerSession(sessionId, currentEpochMillis())) {
                is AppResult.Success -> Unit
                is AppResult.Error -> updateState { copy(error = res.error) }
            }
        }
    }

    private fun saveSpraySession(event: FarmUiEvent.SaveSpraySession) {
        val est = state.value.selectedEstablishment ?: return
        val cycleId = state.value.selectedCycleId ?: return
        val now = currentEpochMillis()
        val sessionId = event.existingId ?: "spray_${now}_${state.value.spraySessions.size + 1}"
        val normalizedProducts = event.products.mapIndexed { idx, p ->
            p.copy(id = "sp_${sessionId}_$idx", sessionId = sessionId)
        }
        val prodTotal = event.productCostTotal ?: normalizedProducts.mapNotNull { it.productCost }.takeIf { it.isNotEmpty() }?.sum()
        val total = listOfNotNull(prodTotal, event.labourCost, event.otherCost).takeIf { it.isNotEmpty() }?.sum()
        val existing = event.existingId?.let { id -> state.value.spraySessions.firstOrNull { it.id == id } }
        val session = SpraySession(
            id = sessionId,
            establishmentId = est.id,
            cycleId = cycleId,
            plotId = est.plotId,
            appliedAtEpochMs = event.appliedAtEpochMs,
            purpose = event.purpose,
            targetName = event.targetName.trim(),
            linkedObservationId = event.linkedObservationId,
            waterVolumeLiters = event.waterVolumeLiters,
            appliedArea = event.appliedArea,
            areaUnit = event.areaUnit,
            applicationMethod = event.applicationMethod,
            preHarvestIntervalDays = event.preHarvestIntervalDays,
            reEntryIntervalHours = event.reEntryIntervalHours,
            labelReference = event.labelReference.trim(),
            safetyNotes = event.safetyNotes.trim(),
            productCostTotal = prodTotal,
            labourCost = event.labourCost,
            otherCost = event.otherCost,
            totalExpense = total,
            photoUri = event.photoUri,
            products = normalizedProducts,
            createdAtEpochMs = existing?.createdAtEpochMs ?: now,
            updatedAtEpochMs = now,
        )
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.saveSpraySession(session)) {
                is AppResult.Success -> {
                    updateState { copy(isSubmitting = false) }
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun deleteSpraySession(sessionId: String) {
        launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            when (val res = repository.deleteSpraySession(sessionId, currentEpochMillis())) {
                is AppResult.Success -> Unit
                is AppResult.Error -> updateState { copy(error = res.error) }
            }
        }
    }

    private fun saveIrrigationSession(event: FarmUiEvent.SaveIrrigationSession) {
        val est = state.value.selectedEstablishment ?: return
        val cycleId = state.value.selectedCycleId ?: return
        val now = currentEpochMillis()
        val sessionId = event.existingId ?: "irr_${now}_${state.value.irrigationSessions.size + 1}"
        val existing = event.existingId?.let { id -> state.value.irrigationSessions.firstOrNull { it.id == id } }
        val session = IrrigationSession(
            id = sessionId,
            establishmentId = est.id,
            cycleId = cycleId,
            plotId = est.plotId,
            irrigatedAtEpochMs = event.irrigatedAtEpochMs,
            method = event.method,
            customMethod = if (event.method == IrrigationMethod.OTHER) event.customMethod.trim() else "",
            waterSource = event.waterSource,
            customWaterSource = if (event.waterSource == WaterSource.OTHER) event.customWaterSource.trim() else "",
            durationValue = event.durationValue,
            durationUnit = event.durationUnit,
            irrigatedArea = event.irrigatedArea,
            areaUnit = event.areaUnit,
            expense = event.expense,
            notes = event.notes.trim(),
            photoUri = event.photoUri,
            createdAtEpochMs = existing?.createdAtEpochMs ?: now,
            updatedAtEpochMs = now,
        )
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.saveIrrigationSession(session)) {
                is AppResult.Success -> {
                    updateState { copy(isSubmitting = false) }
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun deleteIrrigationSession(sessionId: String) {
        launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            when (val res = repository.deleteIrrigationSession(sessionId, currentEpochMillis())) {
                is AppResult.Success -> Unit
                is AppResult.Error -> updateState { copy(error = res.error) }
            }
        }
    }

    private fun saveExpenseSession(event: FarmUiEvent.SaveExpenseSession) {
        val farm = state.value.selectedFarm ?: return
        val est = if (event.cropScoped) state.value.selectedEstablishment else null
        val cycleId = if (event.cropScoped) state.value.selectedCycleId else null
        val now = currentEpochMillis()
        val sessionId = event.existingId ?: "exp_${now}_${state.value.farmExpenseSessions.size + 1}"
        val existing = event.existingId?.let { id ->
            state.value.farmExpenseSessions.firstOrNull { it.id == id }
                ?: state.value.expenseSessions.firstOrNull { it.id == id }
        }
        val session = ExpenseSession(
            id = sessionId,
            farmId = farm.id,
            establishmentId = est?.id,
            cycleId = cycleId,
            plotId = est?.plotId,
            occurredAtEpochMs = event.occurredAtEpochMs,
            category = event.category,
            customCategory = if (event.category == ExpenseCategory.OTHER) event.customCategory.trim() else "",
            amount = event.amount,
            notes = event.notes.trim(),
            photoUri = event.photoUri,
            createdAtEpochMs = existing?.createdAtEpochMs ?: now,
            updatedAtEpochMs = now,
        )
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.saveExpenseSession(session)) {
                is AppResult.Success -> {
                    updateState { copy(isSubmitting = false) }
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun deleteExpenseSession(sessionId: String) {
        launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            when (val res = repository.deleteExpenseSession(sessionId, currentEpochMillis())) {
                is AppResult.Success -> Unit
                is AppResult.Error -> updateState { copy(error = res.error) }
            }
        }
    }

    private fun saveObservation(event: FarmUiEvent.SaveObservation) {
        val est = state.value.selectedEstablishment ?: return
        val cycleId = state.value.selectedCycleId ?: return
        val now = currentEpochMillis()
        val id = event.existingId ?: "obs_${now}_${state.value.observations.size + 1}"
        val obs = CropObservation(
            id = id,
            establishmentId = est.id,
            cycleId = cycleId,
            plotId = est.plotId,
            observedAtEpochMs = event.observedAtEpochMs,
            category = event.category,
            title = event.title.trim(),
            description = event.description.trim(),
            severity = event.severity,
            status = event.status,
            photoUri = event.photoUri,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        launchSafely(onError = { err -> updateState { copy(isSubmitting = false, error = err) } }) {
            updateState { copy(isSubmitting = true, error = null) }
            when (val res = repository.saveObservation(obs)) {
                is AppResult.Success -> {
                    updateState { copy(isSubmitting = false) }
                    sendEffect(FarmUiEffect.Saved)
                }
                is AppResult.Error -> updateState { copy(isSubmitting = false, error = res.error) }
            }
        }
    }

    private fun deleteObservation(observationId: String) {
        launchSafely(onError = { err -> updateState { copy(error = err) } }) {
            when (val res = repository.deleteObservation(observationId, currentEpochMillis())) {
                is AppResult.Success -> Unit
                is AppResult.Error -> updateState { copy(error = res.error) }
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun currentEpochMillis(): Long = Clock.System.now().toEpochMilliseconds()
}
