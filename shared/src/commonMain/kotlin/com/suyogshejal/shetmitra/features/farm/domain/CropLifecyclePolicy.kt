package com.suyogshejal.shetmitra.features.farm.domain

/**
 * Encapsulates crop lifecycle rules outside UI screens so additional crops
 * can be added cleanly.
 */
object CropLifecyclePolicy {
    fun defaultStrategyFor(cropType: CropType): LifecycleStrategy = when (cropType) {
        CropType.POMEGRANATE -> LifecycleStrategy.BAHAR_CONTINUOUS
        CropType.SUGARCANE -> LifecycleStrategy.PLANT_AND_RATOON
        CropType.OTHER -> LifecycleStrategy.SINGLE_SEASON
    }

    fun initialCycleKind(strategy: LifecycleStrategy): CycleKind = when (strategy) {
        LifecycleStrategy.BAHAR_CONTINUOUS -> CycleKind.BAHAR
        LifecycleStrategy.PLANT_AND_RATOON -> CycleKind.PLANT_CROP
        LifecycleStrategy.SINGLE_SEASON -> CycleKind.SEASON
    }

    fun nextCycleSpec(
        strategy: LifecycleStrategy,
        existingCycles: List<ProductionCycle>,
    ): Pair<CycleKind, Int> {
        val last = existingCycles.maxByOrNull { it.cycleNumber }
        val nextNum = (last?.cycleNumber ?: 0) + 1
        return when (strategy) {
            LifecycleStrategy.BAHAR_CONTINUOUS -> CycleKind.BAHAR to nextNum
            LifecycleStrategy.PLANT_AND_RATOON -> {
                if (existingCycles.isEmpty()) {
                    CycleKind.PLANT_CROP to 1
                } else {
                    CycleKind.RATOON to existingCycles.count { it.cycleKind == CycleKind.RATOON } + 1
                }
            }
            LifecycleStrategy.SINGLE_SEASON -> CycleKind.SEASON to nextNum
        }
    }

    fun completesEstablishmentWhenCycleEnds(strategy: LifecycleStrategy): Boolean = when (strategy) {
        LifecycleStrategy.BAHAR_CONTINUOUS -> false
        LifecycleStrategy.PLANT_AND_RATOON -> false
        LifecycleStrategy.SINGLE_SEASON -> true
    }
}
