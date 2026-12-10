package com.suyogshejal.shetmitra.core.design.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists the user's selected color theme and appearance mode across restarts.
 */
interface ThemeStorage {
    fun readThemeId(): String?
    fun writeThemeId(id: String)
    fun readAppearanceMode(): String?
    fun writeAppearanceMode(mode: String)
}

/**
 * In-memory [ThemeStorage] for previews and unit tests.
 */
class InMemoryThemeStorage(
    initialThemeId: String? = null,
    initialAppearanceMode: String? = null,
) : ThemeStorage {
    private var themeId: String? = initialThemeId
    private var appearanceMode: String? = initialAppearanceMode

    override fun readThemeId(): String? = themeId
    override fun writeThemeId(id: String) {
        themeId = id
    }

    override fun readAppearanceMode(): String? = appearanceMode
    override fun writeAppearanceMode(mode: String) {
        appearanceMode = mode
    }
}

/**
 * Reactive theme coordinator keeping color theme and appearance mode
 * independent and persisted without global mutable state.
 */
class ThemeManager(
    private val storage: ThemeStorage,
) {
    private val _config = MutableStateFlow(
        ThemeConfig(
            themeId = ThemeId.fromId(storage.readThemeId()),
            appearanceMode = AppearanceMode.fromTag(storage.readAppearanceMode()),
        )
    )
    val config: StateFlow<ThemeConfig> = _config.asStateFlow()

    fun selectTheme(themeId: ThemeId) {
        if (_config.value.themeId == themeId) return
        storage.writeThemeId(themeId.id)
        _config.value = _config.value.copy(themeId = themeId)
    }

    fun selectAppearanceMode(mode: AppearanceMode) {
        if (_config.value.appearanceMode == mode) return
        storage.writeAppearanceMode(mode.tag)
        _config.value = _config.value.copy(appearanceMode = mode)
    }

    fun resolveScheme(isSystemDark: Boolean): ThemeScheme {
        return ThemeRegistry.resolveScheme(
            config = _config.value,
            isSystemDark = isSystemDark,
        )
    }
}

expect fun createPlatformThemeManager(): ThemeManager
