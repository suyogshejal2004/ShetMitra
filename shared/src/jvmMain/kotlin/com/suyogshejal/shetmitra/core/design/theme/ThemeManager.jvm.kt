package com.suyogshejal.shetmitra.core.design.theme

import java.util.prefs.Preferences

private const val KEY_THEME_ID = "selected_theme_id"
private const val KEY_APPEARANCE_MODE = "selected_appearance_mode"

class JvmThemeStorage : ThemeStorage {
    private val prefs: Preferences =
        Preferences.userRoot().node("com.suyogshejal.shetmitra.theme")

    override fun readThemeId(): String? = prefs.get(KEY_THEME_ID, null)

    override fun writeThemeId(id: String) {
        prefs.put(KEY_THEME_ID, id)
    }

    override fun readAppearanceMode(): String? = prefs.get(KEY_APPEARANCE_MODE, null)

    override fun writeAppearanceMode(mode: String) {
        prefs.put(KEY_APPEARANCE_MODE, mode)
    }
}

actual fun createPlatformThemeManager(): ThemeManager =
    ThemeManager(storage = JvmThemeStorage())
