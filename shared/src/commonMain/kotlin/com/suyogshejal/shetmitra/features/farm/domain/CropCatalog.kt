package com.suyogshejal.shetmitra.features.farm.domain

import org.jetbrains.compose.resources.StringResource
import shetmitra.shared.generated.resources.Res
import shetmitra.shared.generated.resources.crop_bajra
import shetmitra.shared.generated.resources.crop_banana
import shetmitra.shared.generated.resources.crop_black_gram
import shetmitra.shared.generated.resources.crop_chickpea
import shetmitra.shared.generated.resources.crop_chilli
import shetmitra.shared.generated.resources.crop_cotton
import shetmitra.shared.generated.resources.crop_grapes
import shetmitra.shared.generated.resources.crop_green_gram
import shetmitra.shared.generated.resources.crop_groundnut
import shetmitra.shared.generated.resources.crop_jowar
import shetmitra.shared.generated.resources.crop_maize
import shetmitra.shared.generated.resources.crop_onion
import shetmitra.shared.generated.resources.crop_pigeon_pea
import shetmitra.shared.generated.resources.crop_pomegranate
import shetmitra.shared.generated.resources.crop_potato
import shetmitra.shared.generated.resources.crop_rice
import shetmitra.shared.generated.resources.crop_soybean
import shetmitra.shared.generated.resources.crop_sugarcane
import shetmitra.shared.generated.resources.crop_sunflower
import shetmitra.shared.generated.resources.crop_tomato
import shetmitra.shared.generated.resources.crop_turmeric
import shetmitra.shared.generated.resources.crop_wheat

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
    val name: String,
    val durationDays: Int? = null,
    val isPopular: Boolean = false,
)

data class CropCatalogItem(
    val id: String,
    val cropType: CropType,
    val nameRes: StringResource?,
    val englishName: String,
    val isPopular: Boolean,
    val visualKind: CropVisualKind,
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
            varieties = listOf(
                CropVarietyOption("co_86032", "Co 86032", 365, isPopular = true),
                CropVarietyOption("com_0265", "CoM 0265", 360, isPopular = true),
                CropVarietyOption("co_92005", "Co 92005", 375, isPopular = true),
                CropVarietyOption("phule_265", "Phule 265", 360),
                CropVarietyOption("coc_671", "CoC 671", 340),
            ),
        ),
        CropCatalogItem(
            id = "pomegranate",
            cropType = CropType.POMEGRANATE,
            nameRes = Res.string.crop_pomegranate,
            englishName = "Pomegranate",
            isPopular = true,
            visualKind = CropVisualKind.POMEGRANATE,
            varieties = listOf(
                CropVarietyOption("bhagwa", "Bhagwa", 180, isPopular = true),
                CropVarietyOption("super_bhagwa", "Super Bhagwa", 175, isPopular = true),
                CropVarietyOption("ganesh", "Ganesh", 165, isPopular = true),
                CropVarietyOption("arakta", "Arakta", 160),
                CropVarietyOption("mridula", "Mridula", 155),
            ),
        ),
        CropCatalogItem(
            id = "wheat",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_wheat,
            englishName = "Wheat",
            isPopular = true,
            visualKind = CropVisualKind.GRAIN,
            varieties = listOf(
                CropVarietyOption("lokwan", "Lokwan", 120, isPopular = true),
                CropVarietyOption("hd_2189", "HD 2189", 115, isPopular = true),
                CropVarietyOption("tapovan", "Tapovan", 125),
                CropVarietyOption("niaw_301", "NIAW 301", 118),
            ),
        ),
        CropCatalogItem(
            id = "jowar",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_jowar,
            englishName = "Jowar",
            isPopular = false,
            visualKind = CropVisualKind.GRAIN,
            varieties = listOf(
                CropVarietyOption("maldandi_35_1", "Maldandi 35-1", 120, isPopular = true),
                CropVarietyOption("phule_vasudha", "Phule Vasudha", 115, isPopular = true),
                CropVarietyOption("csh_14", "CSH 14", 105),
            ),
        ),
        CropCatalogItem(
            id = "bajra",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_bajra,
            englishName = "Bajra",
            isPopular = false,
            visualKind = CropVisualKind.GRAIN,
            varieties = listOf(
                CropVarietyOption("shradha", "Shradha", 85, isPopular = true),
                CropVarietyOption("saburi", "Saburi", 88),
                CropVarietyOption("mahyco_204", "Mahyco 204", 82),
            ),
        ),
        CropCatalogItem(
            id = "maize",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_maize,
            englishName = "Maize",
            isPopular = false,
            visualKind = CropVisualKind.GRAIN,
            varieties = listOf(
                CropVarietyOption("rajarshi", "Rajarshi", 105, isPopular = true),
                CropVarietyOption("pioneer_3396", "Pioneer 3396", 110, isPopular = true),
                CropVarietyOption("dekalb_900m", "Dekalb 900M", 112),
            ),
        ),
        CropCatalogItem(
            id = "chickpea",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_chickpea,
            englishName = "Chickpea",
            isPopular = false,
            visualKind = CropVisualKind.PULSE,
            varieties = listOf(
                CropVarietyOption("digvijay", "Digvijay", 105, isPopular = true),
                CropVarietyOption("vijay", "Vijay", 100, isPopular = true),
                CropVarietyOption("jaki_9218", "Jaki 9218", 110),
            ),
        ),
        CropCatalogItem(
            id = "onion",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_onion,
            englishName = "Onion",
            isPopular = true,
            visualKind = CropVisualKind.BULB_ROOT,
            varieties = listOf(
                CropVarietyOption("bhima_super", "Bhima Super", 110, isPopular = true),
                CropVarietyOption("n_53", "N-53", 105, isPopular = true),
                CropVarietyOption("bhima_kiran", "Bhima Kiran", 120),
                CropVarietyOption("fursungi", "Phursungi", 125),
            ),
        ),
        CropCatalogItem(
            id = "soybean",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_soybean,
            englishName = "Soybean",
            isPopular = true,
            visualKind = CropVisualKind.PULSE,
            varieties = listOf(
                CropVarietyOption("js_335", "JS 335", 98, isPopular = true),
                CropVarietyOption("js_9305", "JS 9305", 92, isPopular = true),
                CropVarietyOption("phule_sangam", "Phule Sangam", 105),
            ),
        ),
        CropCatalogItem(
            id = "cotton",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_cotton,
            englishName = "Cotton",
            isPopular = false,
            visualKind = CropVisualKind.COTTON_OILSEED,
            varieties = listOf(
                CropVarietyOption("ajit_155", "Ajit 155", 160, isPopular = true),
                CropVarietyOption("rasi_659", "Rasi 659", 155, isPopular = true),
                CropVarietyOption("kabaddi", "Kabaddi BG-II", 165),
            ),
        ),
        CropCatalogItem(
            id = "rice",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_rice,
            englishName = "Rice",
            isPopular = false,
            visualKind = CropVisualKind.GRAIN,
            varieties = listOf(
                CropVarietyOption("indrayani", "Indrayani", 130, isPopular = true),
                CropVarietyOption("jaya", "Jaya", 125),
                CropVarietyOption("kolam", "Wada Kolam", 135),
            ),
        ),
        CropCatalogItem(
            id = "groundnut",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_groundnut,
            englishName = "Groundnut",
            isPopular = false,
            visualKind = CropVisualKind.COTTON_OILSEED,
            varieties = listOf(
                CropVarietyOption("sb_11", "SB 11", 105, isPopular = true),
                CropVarietyOption("tag_24", "TAG 24", 100),
                CropVarietyOption("phule_unhati", "Phule Unnati", 110),
            ),
        ),
        CropCatalogItem(
            id = "tomato",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_tomato,
            englishName = "Tomato",
            isPopular = false,
            visualKind = CropVisualKind.VEGETABLE,
            varieties = listOf(
                CropVarietyOption("abhinav", "Abhinav", 75, isPopular = true),
                CropVarietyOption("arya", "Arya", 70),
                CropVarietyOption("syngenta_1057", "TO-1057", 80),
            ),
        ),
        CropCatalogItem(
            id = "turmeric",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_turmeric,
            englishName = "Turmeric",
            isPopular = false,
            visualKind = CropVisualKind.BULB_ROOT,
            varieties = listOf(
                CropVarietyOption("salem", "Salem", 240, isPopular = true),
                CropVarietyOption("phule_swarupa", "Phule Swarupa", 230),
                CropVarietyOption("rajapuri", "Rajapuri", 245),
            ),
        ),
        CropCatalogItem(
            id = "pigeon_pea",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_pigeon_pea,
            englishName = "Pigeon Pea",
            isPopular = false,
            visualKind = CropVisualKind.PULSE,
            varieties = listOf(
                CropVarietyOption("bsmr_736", "BSMR 736", 170, isPopular = true),
                CropVarietyOption("vipula", "Vipula", 155),
                CropVarietyOption("bdn_711", "BDN 711", 160),
            ),
        ),
        CropCatalogItem(
            id = "green_gram",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_green_gram,
            englishName = "Green Gram",
            isPopular = false,
            visualKind = CropVisualKind.PULSE,
            varieties = listOf(
                CropVarietyOption("kopargaon", "Kopargaon", 65, isPopular = true),
                CropVarietyOption("bm_2002_1", "BM 2002-1", 68),
            ),
        ),
        CropCatalogItem(
            id = "black_gram",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_black_gram,
            englishName = "Black Gram",
            isPopular = false,
            visualKind = CropVisualKind.PULSE,
            varieties = listOf(
                CropVarietyOption("tau_1", "TAU 1", 72, isPopular = true),
                CropVarietyOption("tpu_4", "TPU 4", 75),
            ),
        ),
        CropCatalogItem(
            id = "sunflower",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_sunflower,
            englishName = "Sunflower",
            isPopular = false,
            visualKind = CropVisualKind.COTTON_OILSEED,
            varieties = listOf(
                CropVarietyOption("phule_bhaskar", "Phule Bhaskar", 95, isPopular = true),
                CropVarietyOption("kbsh_44", "KBSH 44", 98),
            ),
        ),
        CropCatalogItem(
            id = "banana",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_banana,
            englishName = "Banana",
            isPopular = false,
            visualKind = CropVisualKind.FRUIT_ORCHARD,
            varieties = listOf(
                CropVarietyOption("grand_naine", "Grand Naine (G9)", 330, isPopular = true),
                CropVarietyOption("shrimanti", "Shrimanti", 345),
                CropVarietyOption("basrai", "Basrai", 350),
            ),
        ),
        CropCatalogItem(
            id = "grapes",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_grapes,
            englishName = "Grapes",
            isPopular = false,
            visualKind = CropVisualKind.FRUIT_ORCHARD,
            varieties = listOf(
                CropVarietyOption("thompson", "Thompson Seedless", 135, isPopular = true),
                CropVarietyOption("sonaka", "Sonaka", 130, isPopular = true),
                CropVarietyOption("manik_chaman", "Manik Chaman", 140),
            ),
        ),
        CropCatalogItem(
            id = "potato",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_potato,
            englishName = "Potato",
            isPopular = false,
            visualKind = CropVisualKind.BULB_ROOT,
            varieties = listOf(
                CropVarietyOption("kufri_jyoti", "Kufri Jyoti", 95, isPopular = true),
                CropVarietyOption("kufri_pukhraj", "Kufri Pukhraj", 85),
            ),
        ),
        CropCatalogItem(
            id = "chilli",
            cropType = CropType.OTHER,
            nameRes = Res.string.crop_chilli,
            englishName = "Chilli",
            isPopular = false,
            visualKind = CropVisualKind.VEGETABLE,
            varieties = listOf(
                CropVarietyOption("teja", "Teja S-17", 150, isPopular = true),
                CropVarietyOption("byadgi", "Byadgi", 160),
                CropVarietyOption("guntur", "Guntur Sannam", 155),
            ),
        ),
    )

    fun findById(id: String): CropCatalogItem? = items.firstOrNull { it.id == id }

    fun visualKindFor(cropCatalogId: String, cropType: CropType): CropVisualKind =
        findById(cropCatalogId)?.visualKind ?: when (cropType) {
            CropType.POMEGRANATE -> CropVisualKind.POMEGRANATE
            CropType.SUGARCANE -> CropVisualKind.SUGARCANE
            CropType.OTHER -> CropVisualKind.CUSTOM
        }
}
