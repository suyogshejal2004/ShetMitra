package com.suyogshejal.shetmitra.core.design.theme

import com.suyogshejal.shetmitra.core.design.schemes.FarmGreenDarkScheme
import com.suyogshejal.shetmitra.core.design.schemes.FarmGreenLightScheme
import com.suyogshejal.shetmitra.core.design.schemes.HarvestDarkScheme
import com.suyogshejal.shetmitra.core.design.schemes.HarvestLightScheme

/**
 * Metadata and validated variants for a registered color theme.
 * A theme only advertises the Light/Dark variants that have actually been provided.
 */
data class RegisteredTheme(
    val id: ThemeId,
    val lightScheme: ThemeScheme?,
    val darkScheme: ThemeScheme?,
) {
    init {
        require(lightScheme != null || darkScheme != null) {
            "Theme $id must provide at least one validated light or dark scheme."
        }
    }

    val supportsLight: Boolean get() = lightScheme != null
    val supportsDark: Boolean get() = darkScheme != null

    fun resolve(preferDark: Boolean): ThemeScheme {
        return if (preferDark) {
            darkScheme ?: lightScheme!!
        } else {
            lightScheme ?: darkScheme!!
        }
    }
}

/**
 * Central registry of all available ShetkariMitra themes.
 * Adding a new theme only requires adding a [ThemeId], defining its scheme(s),
 * and registering it here.
 */
object ThemeRegistry {
    private val entries: Map<ThemeId, RegisteredTheme> = linkedMapOf(
        ThemeId.HARVEST to RegisteredTheme(
            id = ThemeId.HARVEST,
            lightScheme = HarvestLightScheme,
            darkScheme = HarvestDarkScheme,
        ),
        ThemeId.FARM_GREEN to RegisteredTheme(
            id = ThemeId.FARM_GREEN,
            lightScheme = FarmGreenLightScheme,
            darkScheme = FarmGreenDarkScheme,
        ),
    )

    val allThemes: List<RegisteredTheme> get() = entries.values.toList()

    fun get(themeId: ThemeId): RegisteredTheme =
        entries[themeId] ?: entries.getValue(ThemeId.DEFAULT)

    fun resolveScheme(
        config: ThemeConfig,
        isSystemDark: Boolean,
    ): ThemeScheme {
        val preferDark = when (config.appearanceMode) {
            AppearanceMode.SYSTEM -> isSystemDark
            AppearanceMode.LIGHT -> false
            AppearanceMode.DARK -> true
        }
        return get(config.themeId).resolve(preferDark = preferDark)
    }

    /**
     * Validates that every [ThemeId] is registered and every provided [ThemeScheme]
     * matches its registered [ThemeId] and light/dark polarity.
     */
    fun validateAll(): List<String> {
        val errors = mutableListOf<String>()
        ThemeId.entries.forEach { id ->
            val registered = entries[id]
            if (registered == null) {
                errors += "ThemeId.$id is missing from ThemeRegistry."
                return@forEach
            }
            registered.lightScheme?.let { scheme ->
                if (scheme.themeId != id) errors += "Light scheme for $id has mismatched themeId ${scheme.themeId}."
                if (scheme.isDark) errors += "Light scheme for $id has isDark=true."
            }
            registered.darkScheme?.let { scheme ->
                if (scheme.themeId != id) errors += "Dark scheme for $id has mismatched themeId ${scheme.themeId}."
                if (!scheme.isDark) errors += "Dark scheme for $id has isDark=false."
            }
        }
        return errors
    }
}
