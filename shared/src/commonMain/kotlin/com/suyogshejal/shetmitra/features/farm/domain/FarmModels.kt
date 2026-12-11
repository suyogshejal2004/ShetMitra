package com.suyogshejal.shetmitra.features.farm.domain

enum class AreaUnit(val factorToAcres: Double) {
    ACRE(1.0),
    HECTARE(2.47105),
    GUNTHA(0.025);

    fun toAcres(value: Double): Double = value * factorToAcres
}

enum class CropType {
    POMEGRANATE,
    SUGARCANE,
    OTHER,
}

enum class LifecycleStrategy {
    BAHAR_CONTINUOUS,
    PLANT_AND_RATOON,
    SINGLE_SEASON,
}

enum class EstablishmentStatus {
    ACTIVE,
    COMPLETED,
    ARCHIVED,
}

enum class CycleKind {
    BAHAR,
    PLANT_CROP,
    RATOON,
    SEASON,
}

enum class CycleStatus {
    ACTIVE,
    COMPLETED,
    ARCHIVED,
}

enum class FarmRecordType {
    ACTIVITY,
    EXPENSE,
    FERTILIZER,
    SPRAY,
    IRRIGATION,
    LABOUR,
    PEST_OBSERVATION,
    HARVEST,
    JOURNAL_NOTE,
}

data class Farm(
    val id: String,
    val ownerUid: String?,
    val name: String,
    val location: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val totalArea: Double,
    val areaUnit: AreaUnit = AreaUnit.ACRE,
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

data class LandPlot(
    val id: String,
    val farmId: String,
    val name: String,
    val area: Double,
    val areaUnit: AreaUnit = AreaUnit.ACRE,
    val soilType: String = "",
    val notes: String = "",
    val isArchived: Boolean = false,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

data class CropEstablishment(
    val id: String,
    val farmId: String,
    val plotId: String,
    val cropType: CropType,
    val cropCatalogId: String = "",
    val cropName: String = "",
    val variety: String,
    val cultivationArea: Double,
    val areaUnit: AreaUnit = AreaUnit.ACRE,
    val plantedAtEpochMs: Long,
    val lifecycleStrategy: LifecycleStrategy,
    val status: EstablishmentStatus = EstablishmentStatus.ACTIVE,
    val notes: String = "",
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

data class ProductionCycle(
    val id: String,
    val establishmentId: String,
    val parentCycleId: String? = null,
    val cycleKind: CycleKind,
    val cycleNumber: Int,
    val title: String,
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long? = null,
    val status: CycleStatus = CycleStatus.ACTIVE,
    val notes: String = "",
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

/**
 * Unified operational record supporting expenses, activities, inputs, labour,
 * observations, journal notes, and harvest batches with future-ready resource refs.
 */
data class FarmRecord(
    val id: String,
    val establishmentId: String,
    val cycleId: String,
    val plotId: String,
    val recordType: FarmRecordType,
    val title: String,
    val notes: String = "",
    val occurredAtEpochMs: Long,
    val amount: Double? = null,
    val quantity: Double? = null,
    val unit: String? = null,
    val harvestKg: Double? = null,
    val unitPrice: Double? = null,
    val labourCount: Int? = null,
    val wageAmount: Double? = null,
    val workerRefId: String? = null,
    val productRefId: String? = null,
    val equipmentRefId: String? = null,
    val paymentRefId: String? = null,
    val sourceSessionId: String? = null,
    val photoUri: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)
