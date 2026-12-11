package com.suyogshejal.shetmitra.features.farm.domain

data class FertilizerCatalogItem(
    val id: String,
    val englishName: String,
    val defaultType: FertilizerType,
    val defaultUnit: FertilizerQuantityUnit,
    val defaultBagWeightKg: Double? = null,
    val searchAliases: List<String> = emptyList(),
)

object FertilizerCatalog {
    val items: List<FertilizerCatalogItem> = listOf(
        FertilizerCatalogItem("urea", "Urea (46% N)", FertilizerType.CHEMICAL, FertilizerQuantityUnit.BAG, 45.0, listOf("urea", "यूरिया", "युरिया")),
        FertilizerCatalogItem("dap", "DAP (18:46:0)", FertilizerType.CHEMICAL, FertilizerQuantityUnit.BAG, 50.0, listOf("dap", "डीएपी")),
        FertilizerCatalogItem("mop", "Potash / MOP (0:0:60)", FertilizerType.CHEMICAL, FertilizerQuantityUnit.BAG, 50.0, listOf("potash", "mop", "पोटॅश", "पोटाश")),
        FertilizerCatalogItem("npk_19", "19:19:19 Water Soluble", FertilizerType.CHEMICAL, FertilizerQuantityUnit.KG, null, listOf("19:19:19", "191919", "npk")),
        FertilizerCatalogItem("npk_10_26_26", "10:26:26 NPK", FertilizerType.CHEMICAL, FertilizerQuantityUnit.BAG, 50.0, listOf("10:26:26", "102626")),
        FertilizerCatalogItem("npk_12_32_16", "12:32:16 NPK", FertilizerType.CHEMICAL, FertilizerQuantityUnit.BAG, 50.0, listOf("12:32:16", "123216")),
        FertilizerCatalogItem("ssp", "Single Super Phosphate (SSP)", FertilizerType.CHEMICAL, FertilizerQuantityUnit.BAG, 50.0, listOf("ssp", "super phosphate")),
        FertilizerCatalogItem("vermicompost", "Vermicompost", FertilizerType.ORGANIC, FertilizerQuantityUnit.KG, null, listOf("vermi", "gandul khat", "गांडूळ खत", "केंचुआ खाद")),
        FertilizerCatalogItem("fym", "Farm Yard Manure (FYM)", FertilizerType.ORGANIC, FertilizerQuantityUnit.QUINTAL, null, listOf("shenkhat", "शेणखत", "गोबर खाद", "fym")),
        FertilizerCatalogItem("neem_cake", "Neem Cake", FertilizerType.ORGANIC, FertilizerQuantityUnit.KG, null, listOf("nimboli pend", "निंबोळी पेंड", "नीम खली")),
        FertilizerCatalogItem("humic_acid", "Humic Acid", FertilizerType.BIOFERTILIZER, FertilizerQuantityUnit.LITER, null, listOf("humic", "ह्युमिक")),
        FertilizerCatalogItem("micronutrient", "Micronutrient Mix", FertilizerType.MICRONUTRIENT, FertilizerQuantityUnit.KG, null, listOf("micro", "सूक्ष्म अन्नद्रव्ये")),
        FertilizerCatalogItem("zinc", "Zinc Sulphate", FertilizerType.MICRONUTRIENT, FertilizerQuantityUnit.KG, null, listOf("zinc", "झिंक")),
        FertilizerCatalogItem("boron", "Boron", FertilizerType.MICRONUTRIENT, FertilizerQuantityUnit.GRAM, null, listOf("boron", "बोरॉन")),
    )

    fun matches(item: FertilizerCatalogItem, query: String): Boolean {
        val q = query.trim().lowercase().replace(" ", "")
        if (q.isEmpty()) return true
        return (listOf(item.englishName) + item.searchAliases).any {
            it.trim().lowercase().replace(" ", "").contains(q)
        }
    }
}

data class FertilizerTotalSummary(
    val totalMassKg: Double?,
    val totalMassQuintals: Double?,
    val totalVolumeLiters: Double?,
    val otherTotalsByUnit: Map<String, Double>,
)

object FertilizerQuantityCalculator {
    const val DEFAULT_BAG_WEIGHT_KG = 50.0

    /**
     * Returns equivalent kilograms for mass-based units, or null for non-mass/invalid entries.
     */
    fun toMassKg(
        quantity: Double,
        unit: FertilizerQuantityUnit,
        bagWeightKg: Double? = DEFAULT_BAG_WEIGHT_KG,
    ): Double? {
        if (quantity <= 0.0) return null
        return when (unit) {
            FertilizerQuantityUnit.BAG -> {
                val perBag = bagWeightKg ?: DEFAULT_BAG_WEIGHT_KG
                if (perBag <= 0.0) null else quantity * perBag
            }
            FertilizerQuantityUnit.KG -> quantity
            FertilizerQuantityUnit.QUINTAL -> quantity * 100.0
            FertilizerQuantityUnit.GRAM -> quantity / 1000.0
            FertilizerQuantityUnit.LITER,
            FertilizerQuantityUnit.ML,
            FertilizerQuantityUnit.OTHER,
            -> null
        }
    }

    /**
     * Returns equivalent liters for volume-based units, or null otherwise.
     */
    fun toVolumeLiters(
        quantity: Double,
        unit: FertilizerQuantityUnit,
    ): Double? {
        if (quantity <= 0.0) return null
        return when (unit) {
            FertilizerQuantityUnit.LITER -> quantity
            FertilizerQuantityUnit.ML -> quantity / 1000.0
            else -> null
        }
    }

    /**
     * Computes separate compatible totals for mass (kg + quintals), liquid volume (L),
     * and custom/other units. Never mixes liters with kilograms or treats missing as zero.
     */
    fun summarize(products: List<FertilizerProductEntry>): FertilizerTotalSummary {
        val massValues = products.mapNotNull { toMassKg(it.quantity, it.quantityUnit, it.bagWeightKg) }
        val totalMassKg = if (massValues.isEmpty()) null else massValues.sum()
        val totalMassQuintals = totalMassKg?.let { it / 100.0 }

        val volValues = products.mapNotNull { toVolumeLiters(it.quantity, it.quantityUnit) }
        val totalVolumeLiters = if (volValues.isEmpty()) null else volValues.sum()

        val otherTotals = linkedMapOf<String, Double>()
        products.filter { it.quantityUnit == FertilizerQuantityUnit.OTHER && it.quantity > 0.0 }.forEach { entry ->
            val label = entry.customUnitLabel.trim().ifEmpty { "unit" }
            otherTotals[label] = (otherTotals[label] ?: 0.0) + entry.quantity
        }

        return FertilizerTotalSummary(
            totalMassKg = totalMassKg,
            totalMassQuintals = totalMassQuintals,
            totalVolumeLiters = totalVolumeLiters,
            otherTotalsByUnit = otherTotals,
        )
    }
}
