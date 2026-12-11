package com.suyogshejal.shetmitra.features.farm.domain

enum class ComparisonIncompatibilityReason {
    FEWER_THAN_TWO_CYCLES,
    MIXED_CROP_TYPES,
    MIXED_SUGARCANE_PLANT_AND_RATOON,
    MISSING_CULTIVATION_AREA,
}

data class SeasonMetrics(
    val cycle: ProductionCycle,
    val cultivationAcres: Double,
    val totalExpense: Double?,
    val labourCost: Double?,
    val fertilizerCost: Double?,
    val sprayCost: Double?,
    val costPerAcre: Double?,
    val totalHarvestKg: Double?,
    val yieldPerAcreKg: Double?,
    val totalRevenue: Double?,
    val avgSellingPricePerKg: Double?,
    val netProfitOrLoss: Double?,
    val recordCount: Int,
    val missingMetricsCount: Int,
)

sealed interface ComparisonResult {
    data class Incompatible(val reason: ComparisonIncompatibilityReason) : ComparisonResult
    data class Ready(
        val cropType: CropType,
        val seasons: List<SeasonMetrics>,
    ) : ComparisonResult
}

/**
 * Computes real-data season comparisons while distinguishing missing data (null)
 * from actual zero (0.0) and preventing invalid cross-crop/cross-type comparisons.
 */
object SeasonComparisonEngine {
    fun compare(
        establishment: CropEstablishment,
        selectedCycles: List<ProductionCycle>,
        recordsByCycleId: Map<String, List<FarmRecord>>,
        cycleCropTypes: Map<String, CropType> = emptyMap(),
    ): ComparisonResult {
        if (selectedCycles.size < 2) {
            return ComparisonResult.Incompatible(ComparisonIncompatibilityReason.FEWER_THAN_TWO_CYCLES)
        }
        val distinctCrops = selectedCycles.map { cycleCropTypes[it.id] ?: establishment.cropType }.toSet()
        if (distinctCrops.size > 1) {
            return ComparisonResult.Incompatible(ComparisonIncompatibilityReason.MIXED_CROP_TYPES)
        }
        if (establishment.cropType == CropType.SUGARCANE) {
            val kinds = selectedCycles.map { it.cycleKind }.toSet()
            if (CycleKind.PLANT_CROP in kinds && CycleKind.RATOON in kinds) {
                return ComparisonResult.Incompatible(ComparisonIncompatibilityReason.MIXED_SUGARCANE_PLANT_AND_RATOON)
            }
        }
        val acres = establishment.areaUnit.toAcres(establishment.cultivationArea)
        if (acres <= 0.0) {
            return ComparisonResult.Incompatible(ComparisonIncompatibilityReason.MISSING_CULTIVATION_AREA)
        }

        val metrics = selectedCycles.map { cycle ->
            val records = recordsByCycleId[cycle.id].orEmpty()
            computeSeasonMetrics(cycle = cycle, cultivationAcres = acres, records = records)
        }
        return ComparisonResult.Ready(cropType = establishment.cropType, seasons = metrics)
    }

    fun computeSeasonMetrics(
        cycle: ProductionCycle,
        cultivationAcres: Double,
        records: List<FarmRecord>,
    ): SeasonMetrics {
        val expenseRecords = records.filter {
            it.recordType in setOf(
                FarmRecordType.EXPENSE,
                FarmRecordType.FERTILIZER,
                FarmRecordType.SPRAY,
                FarmRecordType.IRRIGATION,
                FarmRecordType.LABOUR,
            ) && it.amount != null
        }
        val totalExpense = if (expenseRecords.isEmpty()) null else expenseRecords.sumOf { it.amount ?: 0.0 }
        val labourCost = sumOptional(records.filter { it.recordType == FarmRecordType.LABOUR }.mapNotNull { it.amount ?: it.wageAmount })
        val fertilizerCost = sumOptional(records.filter { it.recordType == FarmRecordType.FERTILIZER }.mapNotNull { it.amount })
        val sprayCost = sumOptional(records.filter { it.recordType == FarmRecordType.SPRAY }.mapNotNull { it.amount })

        val harvestRecords = records.filter { it.recordType == FarmRecordType.HARVEST }
        val harvestWeights = harvestRecords.mapNotNull { it.harvestKg }
        val totalHarvestKg = sumOptional(harvestWeights)

        val revenueValues = harvestRecords.mapNotNull { rec ->
            when {
                rec.amount != null -> rec.amount
                rec.harvestKg != null && rec.unitPrice != null -> rec.harvestKg * rec.unitPrice
                else -> null
            }
        }
        val totalRevenue = sumOptional(revenueValues)

        val costPerAcre = if (totalExpense != null && cultivationAcres > 0.0) totalExpense / cultivationAcres else null
        val yieldPerAcreKg = if (totalHarvestKg != null && cultivationAcres > 0.0) totalHarvestKg / cultivationAcres else null
        val avgPrice = if (totalRevenue != null && totalHarvestKg != null && totalHarvestKg > 0.0) {
            totalRevenue / totalHarvestKg
        } else {
            null
        }
        val netProfit = if (totalRevenue != null && totalExpense != null) totalRevenue - totalExpense else null

        val missingCount = listOf(
            totalExpense,
            totalHarvestKg,
            totalRevenue,
            avgPrice,
            netProfit,
        ).count { it == null }

        return SeasonMetrics(
            cycle = cycle,
            cultivationAcres = cultivationAcres,
            totalExpense = totalExpense,
            labourCost = labourCost,
            fertilizerCost = fertilizerCost,
            sprayCost = sprayCost,
            costPerAcre = costPerAcre,
            totalHarvestKg = totalHarvestKg,
            yieldPerAcreKg = yieldPerAcreKg,
            totalRevenue = totalRevenue,
            avgSellingPricePerKg = avgPrice,
            netProfitOrLoss = netProfit,
            recordCount = records.size,
            missingMetricsCount = missingCount,
        )
    }

    private fun sumOptional(values: List<Double>): Double? =
        if (values.isEmpty()) null else values.sum()
}
