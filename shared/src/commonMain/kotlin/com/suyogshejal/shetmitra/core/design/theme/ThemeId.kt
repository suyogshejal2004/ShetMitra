package com.suyogshejal.shetmitra.core.design.theme

/**
 * Registered color theme families in ShetkariMitra.
 * Future themes (e.g. OCEAN, LAVENDER, MIDNIGHT, TERRACOTTA) can be added here
 * and registered in [ThemeRegistry] without modifying screens or components.
 */
enum class ThemeId(val id: String) {
    HARVEST("harvest"),
    FARM_GREEN("farm_green");

    companion object {
        val DEFAULT: ThemeId = HARVEST

        fun fromId(id: String?): ThemeId {
            if (id.isNullOrBlank()) return DEFAULT
            val normalized = id.trim().lowercase()
            return entries.firstOrNull { it.id == normalized } ?: DEFAULT
        }
    }
}
