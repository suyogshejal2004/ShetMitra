package com.suyogshejal.shetmitra.core.design.theme

import platform.Foundation.NSUserDefaults

private const val KEY_THEME_ID = "shetmitra_selected_theme_id"
private const val KEY_APPEARANCE_MODE = "shetmitra_selected_appearance_mode"

class IosThemeStorage(
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults,
) : ThemeStorage {
    override fun readThemeId(): String? = defaults.stringForKey(KEY_THEME_ID)

    override fun writeThemeId(id: String) {
        defaults.setObject(id, forKey = KEY_THEME_ID)
    }

    override fun readAppearanceMode(): String? = defaults.stringForKey(KEY_APPEARANCE_MODE)

    override fun writeAppearanceMode(mode: String) {
        defaults.setObject(mode, forKey = KEY_APPEARANCE_MODE)
    }
}

actual fun createPlatformThemeManager(): ThemeManager =
    ThemeManager(storage = IosThemeStorage())
