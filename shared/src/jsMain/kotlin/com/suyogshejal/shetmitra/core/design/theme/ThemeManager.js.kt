package com.suyogshejal.shetmitra.core.design.theme

import kotlinx.browser.window

private const val KEY_THEME_ID = "shetmitra_selected_theme_id"
private const val KEY_APPEARANCE_MODE = "shetmitra_selected_appearance_mode"

class JsThemeStorage : ThemeStorage {
    override fun readThemeId(): String? = runCatching {
        window.localStorage.getItem(KEY_THEME_ID)
    }.getOrNull()

    override fun writeThemeId(id: String) {
        runCatching { window.localStorage.setItem(KEY_THEME_ID, id) }
    }

    override fun readAppearanceMode(): String? = runCatching {
        window.localStorage.getItem(KEY_APPEARANCE_MODE)
    }.getOrNull()

    override fun writeAppearanceMode(mode: String) {
        runCatching { window.localStorage.setItem(KEY_APPEARANCE_MODE, mode) }
    }
}

actual fun createPlatformThemeManager(): ThemeManager =
    ThemeManager(storage = JsThemeStorage())
