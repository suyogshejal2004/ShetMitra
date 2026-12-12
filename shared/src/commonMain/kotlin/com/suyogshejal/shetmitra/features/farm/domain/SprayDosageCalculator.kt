package com.suyogshejal.shetmitra.features.farm.domain

import kotlin.math.roundToLong

enum class SprayDosageBasis {
    CUSTOM,
    PER_TANK,
    PER_LITER,
    PER_ACRE,
}

data class SprayCalculationResult(
    val productQty: Double,
    val productUnit: SprayProductUnit,
    val waterLiters: Double?,
    val formulaDescription: String,
    val isValid: Boolean = true,
) {
    companion object {
        val INVALID = SprayCalculationResult(
            productQty = 0.0,
            productUnit = SprayProductUnit.ML,
            waterLiters = null,
            formulaDescription = "",
            isValid = false,
        )
    }
}

object SprayDosageCalculator {
    fun calculate(
        basis: SprayDosageBasis,
        dosageValue: Double,
        dosageUnit: SprayProductUnit,
        waterLiters: Double,
        tankCapacityLiters: Double,
        tankCount: Int,
        sprayArea: Double,
        unitLabel: String,
        waterWord: String,
        tankWord: String,
        areaWord: String,
    ): SprayCalculationResult {
        return when (basis) {
            SprayDosageBasis.CUSTOM -> {
                if (dosageValue <= 0.0) {
                    SprayCalculationResult.INVALID
                } else {
                    SprayCalculationResult(
                        productQty = dosageValue,
                        productUnit = dosageUnit,
                        waterLiters = waterLiters.takeIf { it > 0.0 },
                        formulaDescription = "",
                    )
                }
            }
            SprayDosageBasis.PER_LITER -> {
                if (dosageValue <= 0.0 || waterLiters <= 0.0) {
                    SprayCalculationResult.INVALID
                } else {
                    val total = dosageValue * waterLiters
                    val desc = "${fmt(dosageValue)} $unitLabel/L × ${fmt(waterLiters)} L $waterWord = ${fmt(total)} $unitLabel"
                    SprayCalculationResult(
                        productQty = total,
                        productUnit = dosageUnit,
                        waterLiters = waterLiters,
                        formulaDescription = desc,
                    )
                }
            }
            SprayDosageBasis.PER_TANK -> {
                if (dosageValue <= 0.0 || tankCount <= 0 || tankCapacityLiters <= 0.0) {
                    SprayCalculationResult.INVALID
                } else {
                    val totalProduct = dosageValue * tankCount
                    val totalWater = tankCapacityLiters * tankCount
                    val desc = "${fmt(dosageValue)} $unitLabel/$tankWord × $tankCount $tankWord = ${fmt(totalProduct)} $unitLabel (${fmt(totalWater)} L)"
                    SprayCalculationResult(
                        productQty = totalProduct,
                        productUnit = dosageUnit,
                        waterLiters = totalWater,
                        formulaDescription = desc,
                    )
                }
            }
            SprayDosageBasis.PER_ACRE -> {
                if (dosageValue <= 0.0 || sprayArea <= 0.0) {
                    SprayCalculationResult.INVALID
                } else {
                    val totalProduct = dosageValue * sprayArea
                    val desc = "${fmt(dosageValue)} $unitLabel/$areaWord × ${fmt(sprayArea)} $areaWord = ${fmt(totalProduct)} $unitLabel"
                    SprayCalculationResult(
                        productQty = totalProduct,
                        productUnit = dosageUnit,
                        waterLiters = waterLiters.takeIf { it > 0.0 },
                        formulaDescription = desc,
                    )
                }
            }
        }
    }

    private fun fmt(value: Double): String {
        val rounded = (value * 100.0).roundToLong() / 100.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            rounded.toString()
        }
    }
}
