package com.suyogshejal.shetmitra.features.farm.ui

import androidx.compose.runtime.Composable
import com.suyogshejal.shetmitra.core.design.components.icons.AppGlyphKind
import com.suyogshejal.shetmitra.features.farm.domain.ApplicationMethod
import com.suyogshejal.shetmitra.features.farm.domain.CropStage
import com.suyogshejal.shetmitra.features.farm.domain.CycleKind
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseCategory
import com.suyogshejal.shetmitra.features.farm.domain.ExpenseSession
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerQuantityUnit
import com.suyogshejal.shetmitra.features.farm.domain.FertilizerType
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationDurationUnit
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationMethod
import com.suyogshejal.shetmitra.features.farm.domain.IrrigationSession
import com.suyogshejal.shetmitra.features.farm.domain.LifecycleStrategy
import com.suyogshejal.shetmitra.features.farm.domain.ObservationCategory
import com.suyogshejal.shetmitra.features.farm.domain.ObservationSeverity
import com.suyogshejal.shetmitra.features.farm.domain.ObservationStatus
import com.suyogshejal.shetmitra.features.farm.domain.PhotoCategory
import com.suyogshejal.shetmitra.features.farm.domain.SprayCategory
import com.suyogshejal.shetmitra.features.farm.domain.SprayProductUnit
import com.suyogshejal.shetmitra.features.farm.domain.SprayPurpose
import com.suyogshejal.shetmitra.features.farm.domain.WaterSource
import com.suyogshejal.shetmitra.localization.AppLanguage
import com.suyogshejal.shetmitra.localization.LocaleFormatter
import org.jetbrains.compose.resources.stringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.cycle_kind_bahar
import shetmitra.shared.generated.resources.cycle_kind_plant
import shetmitra.shared.generated.resources.cycle_kind_ratoon
import shetmitra.shared.generated.resources.cycle_kind_season
import shetmitra.shared.generated.resources.expense_cat_fuel
import shetmitra.shared.generated.resources.expense_cat_labour
import shetmitra.shared.generated.resources.expense_cat_other
import shetmitra.shared.generated.resources.expense_cat_seeds
import shetmitra.shared.generated.resources.expense_cat_supplies
import shetmitra.shared.generated.resources.expense_cat_transport
import shetmitra.shared.generated.resources.fert_type_bio
import shetmitra.shared.generated.resources.fert_type_chemical
import shetmitra.shared.generated.resources.fert_type_micro
import shetmitra.shared.generated.resources.fert_type_organic
import shetmitra.shared.generated.resources.fert_type_other
import shetmitra.shared.generated.resources.irrigation_method_aadvi
import shetmitra.shared.generated.resources.irrigation_method_drip
import shetmitra.shared.generated.resources.irrigation_method_favara
import shetmitra.shared.generated.resources.irrigation_method_flood_furrow
import shetmitra.shared.generated.resources.irrigation_method_other
import shetmitra.shared.generated.resources.irrigation_method_raingun
import shetmitra.shared.generated.resources.irrigation_method_sprinkler
import shetmitra.shared.generated.resources.irrigation_source_borewell
import shetmitra.shared.generated.resources.irrigation_source_canal
import shetmitra.shared.generated.resources.irrigation_source_farm_pond
import shetmitra.shared.generated.resources.irrigation_source_other
import shetmitra.shared.generated.resources.irrigation_source_river
import shetmitra.shared.generated.resources.irrigation_source_stream
import shetmitra.shared.generated.resources.irrigation_source_well
import shetmitra.shared.generated.resources.irrigation_unit_hours
import shetmitra.shared.generated.resources.irrigation_unit_minutes
import shetmitra.shared.generated.resources.method_drip
import shetmitra.shared.generated.resources.method_foliar
import shetmitra.shared.generated.resources.method_other
import shetmitra.shared.generated.resources.method_soil
import shetmitra.shared.generated.resources.obs_cat_disease
import shetmitra.shared.generated.resources.obs_cat_flowering
import shetmitra.shared.generated.resources.obs_cat_fruit_setting
import shetmitra.shared.generated.resources.obs_cat_general
import shetmitra.shared.generated.resources.obs_cat_new_leaves
import shetmitra.shared.generated.resources.obs_cat_pest
import shetmitra.shared.generated.resources.obs_cat_slow_growth
import shetmitra.shared.generated.resources.obs_sev_high
import shetmitra.shared.generated.resources.obs_sev_low
import shetmitra.shared.generated.resources.obs_sev_medium
import shetmitra.shared.generated.resources.obs_status_monitoring
import shetmitra.shared.generated.resources.obs_status_open
import shetmitra.shared.generated.resources.obs_status_resolved
import shetmitra.shared.generated.resources.photo_cat_damage
import shetmitra.shared.generated.resources.photo_cat_disease
import shetmitra.shared.generated.resources.photo_cat_flowering
import shetmitra.shared.generated.resources.photo_cat_fruit_dev
import shetmitra.shared.generated.resources.photo_cat_fruit_setting
import shetmitra.shared.generated.resources.photo_cat_general
import shetmitra.shared.generated.resources.photo_cat_new_leaves
import shetmitra.shared.generated.resources.photo_cat_other
import shetmitra.shared.generated.resources.workspace_lifecycle_bahar
import shetmitra.shared.generated.resources.workspace_lifecycle_ratoon
import shetmitra.shared.generated.resources.workspace_lifecycle_season
import shetmitra.shared.generated.resources.photo_cat_pest
import shetmitra.shared.generated.resources.spray_cat_fungicide
import shetmitra.shared.generated.resources.spray_cat_herbicide
import shetmitra.shared.generated.resources.spray_cat_insecticide
import shetmitra.shared.generated.resources.spray_cat_other
import shetmitra.shared.generated.resources.spray_cat_tonic
import shetmitra.shared.generated.resources.spray_purpose_disease
import shetmitra.shared.generated.resources.spray_purpose_other
import shetmitra.shared.generated.resources.spray_purpose_pest
import shetmitra.shared.generated.resources.spray_purpose_weed
import shetmitra.shared.generated.resources.stage_dormant_rest
import shetmitra.shared.generated.resources.stage_ethrel_defoliation
import shetmitra.shared.generated.resources.stage_flowering
import shetmitra.shared.generated.resources.stage_fruit_development
import shetmitra.shared.generated.resources.stage_fruit_setting
import shetmitra.shared.generated.resources.stage_germination
import shetmitra.shared.generated.resources.stage_grand_growth
import shetmitra.shared.generated.resources.stage_harvest_ready
import shetmitra.shared.generated.resources.stage_land_prep
import shetmitra.shared.generated.resources.stage_maturity_ripening
import shetmitra.shared.generated.resources.stage_tillering
import shetmitra.shared.generated.resources.stage_vegetative
import shetmitra.shared.generated.resources.unit_bag
import shetmitra.shared.generated.resources.unit_gram
import shetmitra.shared.generated.resources.unit_kilogram
import shetmitra.shared.generated.resources.unit_liter
import shetmitra.shared.generated.resources.unit_ml
import shetmitra.shared.generated.resources.unit_other
import shetmitra.shared.generated.resources.unit_quintal

@Composable
fun CropStage.localizedLabel(): String = when (this) {
    CropStage.DORMANT_REST -> stringResource(Res.string.stage_dormant_rest)
    CropStage.ETHREL_DEFOLIATION -> stringResource(Res.string.stage_ethrel_defoliation)
    CropStage.GERMINATION -> stringResource(Res.string.stage_germination)
    CropStage.TILLERING -> stringResource(Res.string.stage_tillering)
    CropStage.LAND_PREP_SOWING -> stringResource(Res.string.stage_land_prep)
    CropStage.VEGETATIVE_GROWTH -> stringResource(Res.string.stage_vegetative)
    CropStage.GRAND_GROWTH -> stringResource(Res.string.stage_grand_growth)
    CropStage.FLOWERING -> stringResource(Res.string.stage_flowering)
    CropStage.FRUIT_SETTING -> stringResource(Res.string.stage_fruit_setting)
    CropStage.FRUIT_DEVELOPMENT -> stringResource(Res.string.stage_fruit_development)
    CropStage.MATURITY_RIPENING -> stringResource(Res.string.stage_maturity_ripening)
    CropStage.HARVEST_READY -> stringResource(Res.string.stage_harvest_ready)
}

@Composable
fun PhotoCategory.localizedLabel(): String = when (this) {
    PhotoCategory.GENERAL_GROWTH -> stringResource(Res.string.photo_cat_general)
    PhotoCategory.NEW_LEAVES -> stringResource(Res.string.photo_cat_new_leaves)
    PhotoCategory.FLOWERING -> stringResource(Res.string.photo_cat_flowering)
    PhotoCategory.FRUIT_SETTING -> stringResource(Res.string.photo_cat_fruit_setting)
    PhotoCategory.FRUIT_DEVELOPMENT -> stringResource(Res.string.photo_cat_fruit_dev)
    PhotoCategory.DISEASE -> stringResource(Res.string.photo_cat_disease)
    PhotoCategory.PEST -> stringResource(Res.string.photo_cat_pest)
    PhotoCategory.DAMAGE -> stringResource(Res.string.photo_cat_damage)
    PhotoCategory.OTHER -> stringResource(Res.string.photo_cat_other)
}

@Composable
fun FertilizerType.localizedLabel(): String = when (this) {
    FertilizerType.ORGANIC -> stringResource(Res.string.fert_type_organic)
    FertilizerType.CHEMICAL -> stringResource(Res.string.fert_type_chemical)
    FertilizerType.BIOFERTILIZER -> stringResource(Res.string.fert_type_bio)
    FertilizerType.MICRONUTRIENT -> stringResource(Res.string.fert_type_micro)
    FertilizerType.OTHER -> stringResource(Res.string.fert_type_other)
}

@Composable
fun ApplicationMethod.localizedLabel(): String = when (this) {
    ApplicationMethod.SOIL -> stringResource(Res.string.method_soil)
    ApplicationMethod.DRIP_FERTIGATION -> stringResource(Res.string.method_drip)
    ApplicationMethod.FOLIAR -> stringResource(Res.string.method_foliar)
    ApplicationMethod.OTHER -> stringResource(Res.string.method_other)
}

@Composable
fun FertilizerQuantityUnit.localizedLabel(): String = when (this) {
    FertilizerQuantityUnit.BAG -> stringResource(Res.string.unit_bag)
    FertilizerQuantityUnit.KG -> stringResource(Res.string.unit_kilogram)
    FertilizerQuantityUnit.QUINTAL -> stringResource(Res.string.unit_quintal)
    FertilizerQuantityUnit.GRAM -> stringResource(Res.string.unit_gram)
    FertilizerQuantityUnit.LITER -> stringResource(Res.string.unit_liter)
    FertilizerQuantityUnit.ML -> stringResource(Res.string.unit_ml)
    FertilizerQuantityUnit.OTHER -> stringResource(Res.string.unit_other)
}

@Composable
fun SprayCategory.localizedLabel(): String = when (this) {
    SprayCategory.INSECTICIDE -> stringResource(Res.string.spray_cat_insecticide)
    SprayCategory.FUNGICIDE -> stringResource(Res.string.spray_cat_fungicide)
    SprayCategory.HERBICIDE -> stringResource(Res.string.spray_cat_herbicide)
    SprayCategory.MICRONUTRIENT_TONIC -> stringResource(Res.string.spray_cat_tonic)
    SprayCategory.OTHER -> stringResource(Res.string.spray_cat_other)
}

@Composable
fun SprayPurpose.localizedLabel(): String = when (this) {
    SprayPurpose.PEST_CONTROL -> stringResource(Res.string.spray_purpose_pest)
    SprayPurpose.DISEASE_CONTROL -> stringResource(Res.string.spray_purpose_disease)
    SprayPurpose.WEED_CONTROL -> stringResource(Res.string.spray_purpose_weed)
    SprayPurpose.OTHER -> stringResource(Res.string.spray_purpose_other)
}

@Composable
fun SprayProductUnit.localizedLabel(): String = when (this) {
    SprayProductUnit.ML -> stringResource(Res.string.unit_ml)
    SprayProductUnit.LITER -> stringResource(Res.string.unit_liter)
    SprayProductUnit.GRAM -> stringResource(Res.string.unit_gram)
    SprayProductUnit.KG -> stringResource(Res.string.unit_kilogram)
}

@Composable
fun ObservationCategory.localizedLabel(): String = when (this) {
    ObservationCategory.NEW_LEAVES -> stringResource(Res.string.obs_cat_new_leaves)
    ObservationCategory.FLOWERING -> stringResource(Res.string.obs_cat_flowering)
    ObservationCategory.FRUIT_SETTING -> stringResource(Res.string.obs_cat_fruit_setting)
    ObservationCategory.PEST -> stringResource(Res.string.obs_cat_pest)
    ObservationCategory.DISEASE -> stringResource(Res.string.obs_cat_disease)
    ObservationCategory.SLOW_GROWTH -> stringResource(Res.string.obs_cat_slow_growth)
    ObservationCategory.GENERAL -> stringResource(Res.string.obs_cat_general)
}

@Composable
fun ObservationSeverity.localizedLabel(): String = when (this) {
    ObservationSeverity.LOW -> stringResource(Res.string.obs_sev_low)
    ObservationSeverity.MEDIUM -> stringResource(Res.string.obs_sev_medium)
    ObservationSeverity.HIGH -> stringResource(Res.string.obs_sev_high)
}

@Composable
fun ObservationStatus.localizedLabel(): String = when (this) {
    ObservationStatus.OPEN -> stringResource(Res.string.obs_status_open)
    ObservationStatus.MONITORING -> stringResource(Res.string.obs_status_monitoring)
    ObservationStatus.RESOLVED -> stringResource(Res.string.obs_status_resolved)
}

@Composable
fun IrrigationMethod.localizedLabel(): String = when (this) {
    IrrigationMethod.DRIP -> stringResource(Res.string.irrigation_method_drip)
    IrrigationMethod.SPRINKLER -> stringResource(Res.string.irrigation_method_sprinkler)
    IrrigationMethod.FAVARA -> stringResource(Res.string.irrigation_method_favara)
    IrrigationMethod.RAINGUN -> stringResource(Res.string.irrigation_method_raingun)
    IrrigationMethod.AADVI -> stringResource(Res.string.irrigation_method_aadvi)
    IrrigationMethod.FLOOD_FURROW -> stringResource(Res.string.irrigation_method_flood_furrow)
    IrrigationMethod.OTHER -> stringResource(Res.string.irrigation_method_other)
}

@Composable
fun WaterSource.localizedLabel(): String = when (this) {
    WaterSource.WELL -> stringResource(Res.string.irrigation_source_well)
    WaterSource.BOREWELL -> stringResource(Res.string.irrigation_source_borewell)
    WaterSource.RIVER -> stringResource(Res.string.irrigation_source_river)
    WaterSource.STREAM -> stringResource(Res.string.irrigation_source_stream)
    WaterSource.CANAL -> stringResource(Res.string.irrigation_source_canal)
    WaterSource.FARM_POND -> stringResource(Res.string.irrigation_source_farm_pond)
    WaterSource.OTHER -> stringResource(Res.string.irrigation_source_other)
}

@Composable
fun IrrigationDurationUnit.localizedLabel(): String = when (this) {
    IrrigationDurationUnit.HOURS -> stringResource(Res.string.irrigation_unit_hours)
    IrrigationDurationUnit.MINUTES -> stringResource(Res.string.irrigation_unit_minutes)
}

@Composable
fun IrrigationSession.resolvedMethodLabel(): String =
    if (method == IrrigationMethod.OTHER && customMethod.isNotBlank()) customMethod else method.localizedLabel()

@Composable
fun IrrigationSession.resolvedSourceLabel(): String =
    if (waterSource == WaterSource.OTHER && customWaterSource.isNotBlank()) customWaterSource else waterSource.localizedLabel()

@Composable
fun ExpenseCategory.localizedLabel(): String = when (this) {
    ExpenseCategory.LABOUR -> stringResource(Res.string.expense_cat_labour)
    ExpenseCategory.FUEL -> stringResource(Res.string.expense_cat_fuel)
    ExpenseCategory.SUPPLIES -> stringResource(Res.string.expense_cat_supplies)
    ExpenseCategory.TRANSPORT -> stringResource(Res.string.expense_cat_transport)
    ExpenseCategory.SEEDS -> stringResource(Res.string.expense_cat_seeds)
    ExpenseCategory.OTHER -> stringResource(Res.string.expense_cat_other)
}

fun ExpenseCategory.glyphKind(): AppGlyphKind = when (this) {
    ExpenseCategory.LABOUR -> AppGlyphKind.LABOUR
    ExpenseCategory.FUEL -> AppGlyphKind.FUEL
    ExpenseCategory.SUPPLIES -> AppGlyphKind.SUPPLIES
    ExpenseCategory.TRANSPORT -> AppGlyphKind.TRANSPORT
    ExpenseCategory.SEEDS -> AppGlyphKind.SEEDS
    ExpenseCategory.OTHER -> AppGlyphKind.RECORDS
}

@Composable
fun ExpenseSession.resolvedCategoryLabel(): String =
    if (category == ExpenseCategory.OTHER && customCategory.isNotBlank()) customCategory else category.localizedLabel()

@Composable
fun LifecycleStrategy.localizedLabel(): String = when (this) {
    LifecycleStrategy.BAHAR_CONTINUOUS -> stringResource(Res.string.workspace_lifecycle_bahar)
    LifecycleStrategy.PLANT_AND_RATOON -> stringResource(Res.string.workspace_lifecycle_ratoon)
    LifecycleStrategy.SINGLE_SEASON -> stringResource(Res.string.workspace_lifecycle_season)
}

@Composable
fun CycleKind.localizedLabel(): String = when (this) {
    CycleKind.BAHAR -> stringResource(Res.string.cycle_kind_bahar)
    CycleKind.PLANT_CROP -> stringResource(Res.string.cycle_kind_plant)
    CycleKind.RATOON -> stringResource(Res.string.cycle_kind_ratoon)
    CycleKind.SEASON -> stringResource(Res.string.cycle_kind_season)
}

fun formatEpochMillisDate(epochMillis: Long, language: AppLanguage): String {
    val z = kotlin.math.floor(epochMillis.toDouble() / 86_400_000.0).toLong() + 719468L
    val era = (if (z >= 0) z else z - 146096L) / 146097L
    val doe = z - era * 146097L
    val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
    val y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val d = (doy - (153L * mp + 2L) / 5L + 1L).toInt()
    val m = (mp + if (mp < 10L) 3L else -9L).toInt()
    val year = (y + if (m <= 2) 1L else 0L).toInt()
    return LocaleFormatter.formatDate(year, m, d, language)
}
