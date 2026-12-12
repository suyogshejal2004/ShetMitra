package com.suyogshejal.shetmitra.features.farm.domain

enum class CropStage {
    DORMANT_REST,
    ETHREL_DEFOLIATION,
    GERMINATION,
    TILLERING,
    LAND_PREP_SOWING,
    VEGETATIVE_GROWTH,
    GRAND_GROWTH,
    FLOWERING,
    FRUIT_SETTING,
    FRUIT_DEVELOPMENT,
    MATURITY_RIPENING,
    HARVEST_READY,
}

object CropStagePolicy {
    fun stagesFor(cropType: CropType): List<CropStage> = when (cropType) {
        CropType.POMEGRANATE -> listOf(
            CropStage.DORMANT_REST,
            CropStage.ETHREL_DEFOLIATION,
            CropStage.FLOWERING,
            CropStage.FRUIT_SETTING,
            CropStage.FRUIT_DEVELOPMENT,
            CropStage.HARVEST_READY,
        )
        CropType.SUGARCANE -> listOf(
            CropStage.GERMINATION,
            CropStage.TILLERING,
            CropStage.GRAND_GROWTH,
            CropStage.MATURITY_RIPENING,
            CropStage.HARVEST_READY,
        )
        CropType.OTHER -> listOf(
            CropStage.LAND_PREP_SOWING,
            CropStage.VEGETATIVE_GROWTH,
            CropStage.FLOWERING,
            CropStage.FRUIT_DEVELOPMENT,
            CropStage.HARVEST_READY,
        )
    }
}

enum class PhotoCategory {
    GENERAL_GROWTH,
    NEW_LEAVES,
    FLOWERING,
    FRUIT_SETTING,
    FRUIT_DEVELOPMENT,
    DISEASE,
    PEST,
    DAMAGE,
    OTHER,
}

data class CropProgressPhoto(
    val id: String,
    val establishmentId: String,
    val cycleId: String,
    val plotId: String,
    val localFilePath: String,
    val photoDateEpochMs: Long,
    val cropStage: CropStage,
    val category: PhotoCategory,
    val notes: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val observationId: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

enum class FertilizerType {
    ORGANIC,
    CHEMICAL,
    BIOFERTILIZER,
    MICRONUTRIENT,
    OTHER,
}

enum class ApplicationMethod {
    SOIL,
    DRIP_FERTIGATION,
    FOLIAR,
    OTHER,
}

enum class FertilizerQuantityUnit {
    BAG,
    KG,
    QUINTAL,
    GRAM,
    LITER,
    ML,
    OTHER,
}

data class FertilizerProductEntry(
    val id: String,
    val sessionId: String,
    val productName: String,
    val fertilizerType: FertilizerType,
    val brand: String = "",
    val quantity: Double,
    val quantityUnit: FertilizerQuantityUnit,
    val bagWeightKg: Double? = null,
    val customUnitLabel: String = "",
    val productCost: Double? = null,
    val photoUri: String? = null,
)

data class FertilizerSession(
    val id: String,
    val establishmentId: String,
    val cycleId: String,
    val plotId: String,
    val appliedAtEpochMs: Long,
    val appliedArea: Double,
    val areaUnit: AreaUnit,
    val applicationMethod: ApplicationMethod,
    val notes: String = "",
    val productCostTotal: Double? = null,
    val labourCost: Double? = null,
    val otherCost: Double? = null,
    val totalExpense: Double? = null,
    val photoUri: String? = null,
    val products: List<FertilizerProductEntry> = emptyList(),
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
) {
    val photoUris: List<String>
        get() = photoUri
            ?.split("\n")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
}

enum class SprayCategory {
    INSECTICIDE,
    FUNGICIDE,
    HERBICIDE,
    MICRONUTRIENT_TONIC,
    OTHER,
}

enum class SprayPurpose {
    PEST_CONTROL,
    DISEASE_CONTROL,
    WEED_CONTROL,
    OTHER,
}

enum class SprayProductUnit {
    ML,
    LITER,
    GRAM,
    KG,
}

data class SprayProductEntry(
    val id: String,
    val sessionId: String,
    val productName: String,
    val brand: String = "",
    val category: SprayCategory,
    val activeIngredient: String = "",
    val quantity: Double,
    val quantityUnit: SprayProductUnit,
    val productCost: Double? = null,
)

data class SpraySession(
    val id: String,
    val establishmentId: String,
    val cycleId: String,
    val plotId: String,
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
    val productCostTotal: Double? = null,
    val labourCost: Double? = null,
    val otherCost: Double? = null,
    val totalExpense: Double? = null,
    val photoUri: String? = null,
    val products: List<SprayProductEntry> = emptyList(),
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
) {
    val photoUris: List<String>
        get() = photoUri
            ?.split("\n")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
}

enum class ObservationCategory {
    NEW_LEAVES,
    FLOWERING,
    FRUIT_SETTING,
    PEST,
    DISEASE,
    SLOW_GROWTH,
    GENERAL,
}

enum class ObservationSeverity {
    LOW,
    MEDIUM,
    HIGH,
}

enum class ObservationStatus {
    OPEN,
    MONITORING,
    RESOLVED,
}

data class CropObservation(
    val id: String,
    val establishmentId: String,
    val cycleId: String,
    val plotId: String,
    val observedAtEpochMs: Long,
    val category: ObservationCategory,
    val title: String,
    val description: String = "",
    val severity: ObservationSeverity? = null,
    val status: ObservationStatus = ObservationStatus.OPEN,
    val photoUri: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
) {
    val photoUris: List<String>
        get() = photoUri
            ?.split("\n")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
}

enum class IrrigationMethod {
    DRIP,
    SPRINKLER,
    FAVARA,
    RAINGUN,
    AADVI,
    FLOOD_FURROW,
    OTHER,
}

enum class WaterSource {
    WELL,
    BOREWELL,
    RIVER,
    STREAM,
    CANAL,
    FARM_POND,
    OTHER,
}

enum class IrrigationDurationUnit {
    HOURS,
    MINUTES,
}

data class IrrigationSession(
    val id: String,
    val establishmentId: String,
    val cycleId: String,
    val plotId: String,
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
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
) {
    val photoUris: List<String>
        get() = photoUri
            ?.split("\n")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
}

enum class ExpenseCategory {
    LABOUR,
    FUEL,
    SUPPLIES,
    TRANSPORT,
    SEEDS,
    OTHER,
}

data class ExpenseSession(
    val id: String,
    val farmId: String,
    val establishmentId: String? = null,
    val cycleId: String? = null,
    val plotId: String? = null,
    val occurredAtEpochMs: Long,
    val category: ExpenseCategory,
    val customCategory: String = "",
    val amount: Double,
    val notes: String = "",
    val photoUri: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
) {
    val photoUris: List<String>
        get() = photoUri
            ?.split("\n")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
}
