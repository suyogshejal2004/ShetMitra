package com.suyogshejal.shetmitra.features.farm.domain

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.crop_banana
import shetmitra.shared.generated.resources.crop_cotton
import shetmitra.shared.generated.resources.crop_grapes
import shetmitra.shared.generated.resources.crop_pomegranate
import shetmitra.shared.generated.resources.crop_sugarcane
import shetmitra.shared.generated.resources.crop_wheat
import shetmitra.shared.generated.resources.var_ban_basrai
import shetmitra.shared.generated.resources.var_ban_grand_naine
import shetmitra.shared.generated.resources.var_ban_mahalaxmi
import shetmitra.shared.generated.resources.var_ban_phule_pride
import shetmitra.shared.generated.resources.var_ban_shrimanti
import shetmitra.shared.generated.resources.var_cot_ajeet199
import shetmitra.shared.generated.resources.var_cot_ajit155
import shetmitra.shared.generated.resources.var_cot_dhanwantary
import shetmitra.shared.generated.resources.var_cot_kabaddi
import shetmitra.shared.generated.resources.var_cot_rasi659
import shetmitra.shared.generated.resources.var_grp_crimson
import shetmitra.shared.generated.resources.var_grp_manik
import shetmitra.shared.generated.resources.var_grp_sharad
import shetmitra.shared.generated.resources.var_grp_sonaka
import shetmitra.shared.generated.resources.var_grp_tas
import shetmitra.shared.generated.resources.var_grp_thompson
import shetmitra.shared.generated.resources.var_pom_arakta
import shetmitra.shared.generated.resources.var_pom_bhagwa
import shetmitra.shared.generated.resources.var_pom_ganesh
import shetmitra.shared.generated.resources.var_pom_mridula
import shetmitra.shared.generated.resources.var_pom_phule_bhagwa
import shetmitra.shared.generated.resources.var_pom_super_bhagwa
import shetmitra.shared.generated.resources.var_sc_co86032
import shetmitra.shared.generated.resources.var_sc_co92005
import shetmitra.shared.generated.resources.var_sc_coc671
import shetmitra.shared.generated.resources.var_sc_com0265
import shetmitra.shared.generated.resources.var_sc_covsi9805
import shetmitra.shared.generated.resources.var_sc_phule10001
import shetmitra.shared.generated.resources.var_wht_hd2189
import shetmitra.shared.generated.resources.var_wht_lokwan
import shetmitra.shared.generated.resources.var_wht_macs6222
import shetmitra.shared.generated.resources.var_wht_samadhan
import shetmitra.shared.generated.resources.var_wht_tapovan
import shetmitra.shared.generated.resources.var_wht_trimbak

enum class CropVisualKind {
    SUGARCANE,
    POMEGRANATE,
    GRAIN,
    PULSE,
    BULB_ROOT,
    FRUIT_ORCHARD,
    VEGETABLE,
    COTTON_OILSEED,
    CUSTOM,
}

data class CropVarietyOption(
    val id: String,
    val nameRes: StringResource,
    val englishName: String,
    val durationDays: Int? = null,
    val isPopular: Boolean = false,
    val searchAliases: List<String> = emptyList(),
)

data class CropCatalogItem(
    val id: String,
    val cropType: CropType,
    val nameRes: StringResource?,
    val englishName: String,
    val isPopular: Boolean,
    val visualKind: CropVisualKind,
    val imageRes: DrawableResource? = null,
    val searchAliases: List<String> = emptyList(),
    val varieties: List<CropVarietyOption>,
)

object CropCatalog {
    val items: List<CropCatalogItem> = listOf(
        CropCatalogItem(
            id = "sugarcane",
            cropType = CropType.SUGARCANE,
            nameRes = Res.string.crop_sugarcane,
            englishName = "Sugarcane",
            isPopular = true,
            visualKind = CropVisualKind.SUGARCANE,
            imageRes = Res.drawable.crop_sugarcane,
            searchAliases = listOf("us", "oos", "ganna", "ऊस", "गन्ना", "cane"),
            varieties = listOf(
                CropVarietyOption("co_86032", Res.string.var_sc_co86032, "Co 86032 (Nira)", 365, isPopular = true, searchAliases = listOf("86032", "nira")),
                CropVarietyOption("com_0265", Res.string.var_sc_com0265, "CoM 0265 (Phule 265)", 360, isPopular = true, searchAliases = listOf("0265", "phule265")),
                CropVarietyOption("co_92005", Res.string.var_sc_co92005, "Co 92005", 375, isPopular = true, searchAliases = listOf("92005")),
                CropVarietyOption("coc_671", Res.string.var_sc_coc671, "CoC 671 (Vasant 1)", 340, searchAliases = listOf("671", "vasant")),
                CropVarietyOption("covsi_9805", Res.string.var_sc_covsi9805, "CoVSI 9805", 360, searchAliases = listOf("9805")),
                CropVarietyOption("phule_10001", Res.string.var_sc_phule10001, "Phule 10001", 360, searchAliases = listOf("10001")),
            ),
        ),
        CropCatalogItem(
            id = "pomegranate",
            cropType = CropType.POMEGRANATE,
            nameRes = Res.string.crop_pomegranate,
            englishName = "Pomegranate",
            isPopular = true,
            visualKind = CropVisualKind.POMEGRANATE,
            imageRes = Res.drawable.crop_pomegranate,
            searchAliases = listOf("dalimb", "dalimba", "dalim", "anar", "anaar", "डाळिंब", "अनार"),
            varieties = listOf(
                CropVarietyOption("bhagwa", Res.string.var_pom_bhagwa, "Bhagwa", 180, isPopular = true),
                CropVarietyOption("super_bhagwa", Res.string.var_pom_super_bhagwa, "Super Bhagwa", 175, isPopular = true),
                CropVarietyOption("ganesh", Res.string.var_pom_ganesh, "Ganesh", 165, isPopular = true),
                CropVarietyOption("arakta", Res.string.var_pom_arakta, "Arakta", 160),
                CropVarietyOption("mridula", Res.string.var_pom_mridula, "Mridula", 155),
                CropVarietyOption("phule_bhagwa_super", Res.string.var_pom_phule_bhagwa, "Phule Bhagwa Super", 175),
            ),
        ),
        CropCatalogItem(
            id = "grapes",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_grapes,
            englishName = "Grapes",
            isPopular = true,
            visualKind = CropVisualKind.FRUIT_ORCHARD,
            imageRes = Res.drawable.crop_grapes,
            searchAliases = listOf("drakshe", "draksha", "draksh", "angur", "angoor", "द्राक्ष", "द्राक्षे", "अंगूर"),
            varieties = listOf(
                CropVarietyOption("thompson_seedless", Res.string.var_grp_thompson, "Thompson Seedless", 135, isPopular = true),
                CropVarietyOption("sonaka", Res.string.var_grp_sonaka, "Sonaka", 130, isPopular = true),
                CropVarietyOption("sharad_seedless", Res.string.var_grp_sharad, "Sharad Seedless", 135, isPopular = true),
                CropVarietyOption("manik_chaman", Res.string.var_grp_manik, "Manik Chaman", 140),
                CropVarietyOption("tas_a_ganesh", Res.string.var_grp_tas, "Tas-A-Ganesh", 135),
                CropVarietyOption("crimson_seedless", Res.string.var_grp_crimson, "Crimson Seedless", 145),
            ),
        ),
        CropCatalogItem(
            id = "wheat",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_wheat,
            englishName = "Wheat",
            isPopular = true,
            visualKind = CropVisualKind.GRAIN,
            imageRes = Res.drawable.crop_wheat,
            searchAliases = listOf("gehu", "gehun", "gahu", "gahoon", "गहू", "गेहूं"),
            varieties = listOf(
                CropVarietyOption("lokwan", Res.string.var_wht_lokwan, "Lokwan", 120, isPopular = true),
                CropVarietyOption("hd_2189", Res.string.var_wht_hd2189, "HD 2189", 115, isPopular = true),
                CropVarietyOption("tapovan", Res.string.var_wht_tapovan, "Tapovan (NIAW 917)", 120, isPopular = true),
                CropVarietyOption("phule_samadhan", Res.string.var_wht_samadhan, "Phule Samadhan (NIAW 1994)", 118),
                CropVarietyOption("trimbak", Res.string.var_wht_trimbak, "Trimbak (NIAW 301)", 115),
                CropVarietyOption("macs_6222", Res.string.var_wht_macs6222, "MACS 6222", 118),
            ),
        ),
        CropCatalogItem(
            id = "banana",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_banana,
            englishName = "Banana",
            isPopular = true,
            visualKind = CropVisualKind.FRUIT_ORCHARD,
            imageRes = Res.drawable.crop_banana,
            searchAliases = listOf("keli", "kele", "kela", "केळी", "केले", "केला"),
            varieties = listOf(
                CropVarietyOption("grand_naine", Res.string.var_ban_grand_naine, "Grand Naine (G9)", 330, isPopular = true),
                CropVarietyOption("shrimanti", Res.string.var_ban_shrimanti, "Shrimanti", 345, isPopular = true),
                CropVarietyOption("basrai", Res.string.var_ban_basrai, "Basrai", 350),
                CropVarietyOption("phule_pride", Res.string.var_ban_phule_pride, "Phule Pride", 335),
                CropVarietyOption("mahalaxmi", Res.string.var_ban_mahalaxmi, "Mahalaxmi", 340),
            ),
        ),
        CropCatalogItem(
            id = "cotton",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_cotton,
            englishName = "Cotton",
            isPopular = true,
            visualKind = CropVisualKind.COTTON_OILSEED,
            imageRes = Res.drawable.crop_cotton,
            searchAliases = listOf("kapus", "kapas", "rui", "कापूस", "कपास"),
            varieties = listOf(
                CropVarietyOption("ajit_155", Res.string.var_cot_ajit155, "Ajit 155 BG-II", 160, isPopular = true),
                CropVarietyOption("rasi_659", Res.string.var_cot_rasi659, "Rasi 659 BG-II", 155, isPopular = true),
                CropVarietyOption("ajeet_199", Res.string.var_cot_ajeet199, "Ajeet 199 BG-II", 160),
                CropVarietyOption("kabaddi", Res.string.var_cot_kabaddi, "Kabaddi BG-II", 165),
                CropVarietyOption("phule_dhanwantary", Res.string.var_cot_dhanwantary, "Phule Dhanwantary", 150),
            ),
        ),
    )

    fun findById(id: String): CropCatalogItem? = items.firstOrNull { it.id == id }

    fun imageResFor(cropCatalogId: String, cropType: CropType): DrawableResource? =
        findById(cropCatalogId)?.imageRes ?: when (cropType) {
            CropType.POMEGRANATE -> Res.drawable.crop_pomegranate
            CropType.SUGARCANE -> Res.drawable.crop_sugarcane
            CropType.OTHER -> null
        }

    fun visualKindFor(cropCatalogId: String, cropType: CropType): CropVisualKind =
        findById(cropCatalogId)?.visualKind ?: when (cropType) {
            CropType.POMEGRANATE -> CropVisualKind.POMEGRANATE
            CropType.SUGARCANE -> CropVisualKind.SUGARCANE
            CropType.OTHER -> CropVisualKind.CUSTOM
        }

    fun matchesQuery(
        item: CropCatalogItem,
        localizedName: String,
        query: String,
    ): Boolean {
        val normalizedQuery = normalizeSearch(query)
        if (normalizedQuery.isEmpty()) return true
        val candidates = buildList {
            add(localizedName)
            add(item.englishName)
            addAll(item.searchAliases)
        }
        return candidates.any { candidate ->
            val normalizedCandidate = normalizeSearch(candidate)
            if (normalizedQuery.length <= 2) {
                normalizedCandidate.startsWith(normalizedQuery)
            } else {
                normalizedCandidate.contains(normalizedQuery)
            }
        }
    }

    fun matchesVarietyOption(
        localizedName: String,
        option: CropVarietyOption,
        query: String,
    ): Boolean {
        val normalizedQuery = normalizeSearch(query)
        if (normalizedQuery.isEmpty()) return true
        val candidates = listOf(localizedName, option.englishName) + option.searchAliases
        return candidates.any { normalizeSearch(it).contains(normalizedQuery) }
    }

    fun matchesVarietyQuery(varietyName: String, query: String): Boolean {
        val normalizedQuery = normalizeSearch(query)
        if (normalizedQuery.isEmpty()) return true
        return normalizeSearch(varietyName).contains(normalizedQuery)
    }

    private fun normalizeSearch(text: String): String =
        text.trim().lowercase().replace(" ", "").replace("-", "")
}
